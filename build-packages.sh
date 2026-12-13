#!/usr/bin/env bash
# Requires JDK 17, Android SDK 35/build-tools 35.0.0, Gradle 8.9.
# No random signing fallback. Keep the same keystore, password and SHA256 forever.
set -euo pipefail
cd "$(dirname "$0")"
ROOT=$PWD
OUT="$ROOT/installers"
APK_NAME=BMS_Ride20_Android_v6.6.6_r22.apk
APP_ID=io.bmsride.monitor
for var in BMS_RELEASE_KEYSTORE_B64 BMS_RELEASE_KEYSTORE_PASSWORD BMS_RELEASE_CERT_SHA256; do
  if [[ -z "${!var:-}" ]]; then echo "Missing signing secret: $var" >&2; exit 2; fi
done
expected=$(printf '%s' "$BMS_RELEASE_CERT_SHA256" | tr -d '[:space:]:' | tr '[:upper:]' '[:lower:]')
[[ "$expected" =~ ^[0-9a-f]{64}$ ]] || { echo 'Invalid certificate SHA256' >&2; exit 2; }
umask 077
KEYS=$(mktemp -d "${RUNNER_TEMP:-${TMPDIR:-/tmp}}/bms-sign.XXXXXXXX")
trap 'rm -rf "$KEYS"' EXIT
printf '%s' "$BMS_RELEASE_KEYSTORE_B64" | base64 -d > "$KEYS/signing.p12"
# Validate the password, alias and certificate before any build. Do not print private data.
keytool -exportcert -storetype PKCS12 -keystore "$KEYS/signing.p12" -alias bms-release -storepass:env BMS_RELEASE_KEYSTORE_PASSWORD -file "$KEYS/cert.der"
actual=$(sha256sum "$KEYS/cert.der" | cut -d' ' -f1)
[[ "$actual" == "$expected" ]] || { echo 'Signing certificate mismatch; refusing to build' >&2; exit 2; }
if [[ -n "${BMS_INSTALLED_CERT_SHA256:-}" ]]; then
  installed=$(printf '%s' "$BMS_INSTALLED_CERT_SHA256" | tr -d '[:space:]:' | tr '[:upper:]' '[:lower:]')
  [[ "$installed" =~ ^[0-9a-f]{64}$ ]] || { echo 'Invalid installed APK SHA256' >&2; exit 2; }
  [[ "$actual" == "$installed" ]] || { echo 'Installed APK certificate differs; cannot create an in-place update. Keep the installed app.' >&2; exit 2; }
  echo 'Installed APK certificate matches fixed signing certificate.'
fi
echo "Fixed signing certificate verified."
if [[ "${1:-android}" == check-signing ]]; then exit 0; fi
[[ "${1:-android}" == android ]] || { echo 'Usage: bash build-packages.sh [android|check-signing]' >&2; exit 2; }
mkdir -p "$OUT"
rm -f "$OUT/$APK_NAME" "$OUT/APK-signature.txt" "$OUT/release-certificate.txt" "$OUT/APK-package.txt"
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
[[ -n "$sdk" ]] || { echo 'Set ANDROID_HOME to your Android SDK path.' >&2; exit 1; }
bt="$sdk/build-tools/35.0.0"
test -x "$bt/apksigner" && test -x "$bt/zipalign" && test -x "$bt/aapt"
(cd android && env -u BMS_RELEASE_KEYSTORE_B64 -u BMS_RELEASE_KEYSTORE_PASSWORD -u BMS_RELEASE_CERT_SHA256 gradle --no-daemon :app:assembleRelease)
apk="$ROOT/android/app/build/outputs/apk/release/app-release-unsigned.apk"
test -s "$apk"
"$bt/zipalign" -P 16 -f 4 "$apk" "$KEYS/aligned.apk"
"$bt/apksigner" sign --ks "$KEYS/signing.p12" --ks-type PKCS12 --ks-key-alias bms-release --ks-pass env:BMS_RELEASE_KEYSTORE_PASSWORD --key-pass env:BMS_RELEASE_KEYSTORE_PASSWORD --out "$KEYS/signed.apk" "$KEYS/aligned.apk"
"$bt/apksigner" verify --verbose --print-certs "$KEYS/signed.apk" | tee "$OUT/APK-signature.txt"
verified=$(sed -n 's/^Signer #1 certificate SHA-256 digest: //p' "$OUT/APK-signature.txt" | tr -d '[:space:]:' | tr '[:upper:]' '[:lower:]')
[[ "$verified" == "$expected" ]] || { echo 'APK certificate mismatch' >&2; exit 2; }
"$bt/aapt" dump badging "$KEYS/signed.apk" > "$KEYS/badging.txt"
grep '^package:' "$KEYS/badging.txt" > "$OUT/APK-package.txt"
grep -F "package: name='$APP_ID'" "$OUT/APK-package.txt" >/dev/null || { echo 'APK package mismatch' >&2; exit 2; }
expected_version=$(sed -nE 's/.*versionCode[[:space:]]+([0-9]+).*/\1/p' android/app/build.gradle)
[[ "$expected_version" =~ ^[0-9]+$ ]] || { echo 'Cannot read versionCode' >&2; exit 2; }
grep -F "versionCode='$expected_version'" "$OUT/APK-package.txt" >/dev/null || { echo 'APK versionCode mismatch' >&2; exit 2; }
printf 'SHA-256: %s\n' "$actual" > "$OUT/release-certificate.txt"
mv "$KEYS/signed.apk" "$OUT/$APK_NAME"
echo 'Fixed-signature APK successfully generated.'
