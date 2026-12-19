#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
suite=com.google.samples.apps.nowinandroid.homework.tests.ReadingTest
if [[ -n ${1:-} ]]; then suite+="#$1"; fi
run_id="$(date +%s)-$$"
out=build/homework/$run_id
remote=/sdcard/Download/hw10/$run_id
mkdir -p "$out"
adb wait-for-device
adb shell mkdir -p "$remote"
adb logcat -v threadtime -T 1 HomeworkUI:I AndroidRuntime:E TestRunner:I '*:S' > "$out/logcat.txt" &
logger_pid=$!
collect() {
    local status=$?
    kill "$logger_pid" 2>/dev/null || true
    wait "$logger_pid" 2>/dev/null || true
    adb pull "$remote/." "$out/" || echo "Could not retrieve device files" >&2
    exit "$status"
}
trap collect EXIT
./gradlew :app:connectedDemoDebugAndroidTest \
    "-Pandroid.testInstrumentationRunnerArguments.class=$suite" \
    "-Pandroid.testInstrumentationRunnerArguments.hwRunId=$run_id" \
    --stacktrace --max-workers=4 -Pkotlin.compiler.execution.strategy=in-process
