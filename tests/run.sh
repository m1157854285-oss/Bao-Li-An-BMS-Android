#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
J=android/app/src/main/java/io/bmsride/monitor
T=$(mktemp -d); trap 'rm -rf "$T"' EXIT
javac -encoding UTF-8 -d "$T" "$J"/{AutoGps,GpsFilter,LastDevice,Lk86Decoder,Odometer,LegacyMileage,Protocol,RangeEstimate,RideClock,TripEnergy,TripHistory,UiRules,RideMath,Rev8Math,Rev9Math,ParkingLogic,MapProjection}.java tests/*Test.java
for f in tests/*Test.java; do java -cp "$T" "io.bmsride.monitor.$(basename "$f" .java)"; done
