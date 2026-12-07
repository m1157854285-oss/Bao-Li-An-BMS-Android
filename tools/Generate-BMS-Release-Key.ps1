# Run on your own Windows PC with Java 17 (JDK). Never upload the generated folder.
$ErrorActionPreference = 'Stop'
$keytool = Get-Command keytool.exe -ErrorAction SilentlyContinue
if ($keytool) { $kt = $keytool.Source }
elseif ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME 'bin\keytool.exe'))) { $kt = Join-Path $env:JAVA_HOME 'bin\keytool.exe' }
else { throw 'JDK keytool not found. Install JDK 17, reopen PowerShell, and run again.' }
$dir = Join-Path $env:USERPROFILE 'BMS-release-signing'
if (Test-Path $dir) { throw "Signing folder already exists: $dir. Do NOT regenerate or replace your key. Use the existing backup." }
New-Item -ItemType Directory -Path $dir | Out-Null
$p12 = Join-Path $dir 'bms-release.p12'
$der = Join-Path $dir 'certificate.der'
$bytes = New-Object byte[] 24
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
$password = [BitConverter]::ToString($bytes).Replace('-','').ToLowerInvariant()
$env:BMS_SIGN_GEN_PASSWORD = $password
try {
  & $kt -genkeypair -alias bms-release -keyalg RSA -keysize 3072 -sigalg SHA256withRSA -validity 36500 -dname 'CN=BMS Release APK Signing' -storetype PKCS12 -keystore $p12 '-storepass:env' BMS_SIGN_GEN_PASSWORD -noprompt
  if ($LASTEXITCODE -ne 0) { throw 'Key generation failed.' }
  & $kt -exportcert -alias bms-release -storetype PKCS12 -keystore $p12 '-storepass:env' BMS_SIGN_GEN_PASSWORD -file $der
  if ($LASTEXITCODE -ne 0) { throw 'Certificate export failed.' }
  [IO.File]::WriteAllText((Join-Path $dir 'BMS_RELEASE_KEYSTORE_B64.txt'), [Convert]::ToBase64String([IO.File]::ReadAllBytes($p12)), [Text.Encoding]::ASCII)
  [IO.File]::WriteAllText((Join-Path $dir 'BMS_RELEASE_KEYSTORE_PASSWORD.txt'), $password, [Text.Encoding]::ASCII)
  [IO.File]::WriteAllText((Join-Path $dir 'BMS_RELEASE_CERT_SHA256.txt'), (Get-FileHash -Algorithm SHA256 $der).Hash.ToLowerInvariant(), [Text.Encoding]::ASCII)
} finally { Remove-Item Env:BMS_SIGN_GEN_PASSWORD -ErrorAction SilentlyContinue }
Write-Host "Created signing backup in $dir"
Write-Host 'Copy the three TXT contents to GitHub Actions repository secrets with matching names (without .txt).'
Write-Host 'Back up the entire folder privately. Do not upload it or share its contents.'
Invoke-Item $dir
