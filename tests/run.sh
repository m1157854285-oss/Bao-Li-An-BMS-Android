#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
J=android/app/src/main/java/io/bmsride/monitor
T=$(mktemp -d); trap 'rm -rf "$T"' EXIT
javac -encoding UTF-8 -d "$T" "$J"/{AutoGps,GpsFilter,LastDevice,Lk86Decoder,Odometer,Protocol,RangeEstimate,RideClock,TripEnergy,TripHistory,UiRules,RideMath,Rev8Math,Rev9Math,MapProjection,HistoryRoute,CellChartScale,DashboardOrder,AmapWebUrls,AmapWebTrack,HistoryPlan,WidgetDisplay}.java tests/*Test.java
for f in tests/*Test.java; do
  # Comment-only tombstones replace the retired test source on GitHub web uploads.
  name=$(basename "$f" .java)
  [[ -f "$T/io/bmsride/monitor/$name.class" ]] || { case "$name" in ParkingLogicTest|LegacyMileageTest) continue;; *) echo "Missing test class $name" >&2; exit 1;; esac; }
  java -cp "$T" "io.bmsride.monitor.$name"
done
