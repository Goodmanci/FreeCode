#!/usr/bin/env bash
# Runs inside a booted Android emulator from the workflow's android-emulator-runner step.
# Builds are already done; this installs MyFinance + its test APK, runs ScreenshotTest,
# and pulls the PNGs the test saved under the app's private files/screenshots/.
#
# The workflow sets ATTEMPT_API (33 / 34). Every attempt ends by writing
#   attempts/api<ATTEMPT_API>.txt            api, outcome, reason, elapsed_s, finished_utc
#   attempts/api<ATTEMPT_API>-boot-progress.log
#   attempts/api<ATTEMPT_API>-instrument.log  (when the test started)
# so the run summary can report what happened on each image, even after a fallback
# wiped screenshots/ and .ci-state/ for the next attempt.
#
# Writes .ci-state/boot-ok once the emulator is booted and both APKs are installed,
# so the workflow can tell "emulator never came up" (fall back to the other image)
# apart from "app/test failed after boot" (do not retry on another image).
#
# Timeout strategy (step timeout 22 min, job timeout 65 min): the script watches its
# own phases and exits with a reason; every line also goes to boot-progress.log and is
# flushed immediately, so the diagnostics steps have a trail even if the runner kills
# the step mid-way.
set -uo pipefail

PKG="com.myfinance.offline"
TEST_PKG="${PKG}.test"
RUNNER="androidx.test.runner.AndroidJUnitRunner"
OUT="screenshots"
STATE=".ci-state"
PROGRESS="boot-progress.log"
ATTEMPTS="attempts"
ATTEMPT_API="${ATTEMPT_API:-local}"       # set by the workflow step (33 / 34)

BOOT_TIMEOUT="${BOOT_TIMEOUT:-360}"       # seconds to wait for sys.boot_completed
INSTALL_TIMEOUT="${INSTALL_TIMEOUT:-150}" # per APK
INSTR_TIMEOUT="${INSTR_TIMEOUT:-540}"     # ScreenshotTest run (many steps, each with a settle pause + PNG)

ADB="$(command -v adb || echo "${ANDROID_HOME:-${ANDROID_SDK_ROOT:-/usr/local/lib/android/sdk}}/platform-tools/adb")"

APP_APK="app/build/outputs/apk/debug/app-debug.apk"
TEST_APK="app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk"

log() { echo "[$(date -u +%H:%M:%S)] $*" | tee -a "$PROGRESS"; }

# Timing: SCRIPT_START is when this script started, EMU_START_EPOCH is when the
# emulator (qemu-system) process came up, BOOTED_EPOCH is when sys.boot_completed
# flipped to 1 (empty if the emulator never finished booting).
# Boot time = BOOTED_EPOCH - EMU_START_EPOCH, so the runner's AVD setup and
# emulator launch (step start -> EMU_START_EPOCH) are reported separately.
SCRIPT_START="$(date -u +%s)"
EMU_START_EPOCH=""
BOOTED_EPOCH=""

# Epoch at which the emulator process started, from `ps` etimes (seconds since start).
# The runner creates the AVD and launches the emulator before this script runs, so
# the oldest qemu-system process is the emulator instance. Returns 1 if not found.
emulator_start_epoch() {
  local et
  et="$(ps -eo etimes=,args= 2>/dev/null | awk '{ et = $1; $1 = ""; if ($0 ~ /[q]emu-system/) print et }' | sort -n | tail -n 1)"
  case "$et" in ''|*[!0-9]*) return 1 ;; esac
  echo $(( $(date -u +%s) - et ))
}

# Write this attempt's report and log copies, then exit with the given code.
finish() {
  local outcome="$1" reason="$2" code="$3"
  mkdir -p "$ATTEMPTS"
  {
    echo "api=$ATTEMPT_API"
    echo "outcome=$outcome"
    echo "reason=$reason"
    echo "script_start_epoch=${SCRIPT_START}"
    echo "emu_start_epoch=${EMU_START_EPOCH}"
    echo "booted_epoch=${BOOTED_EPOCH}"
    echo "elapsed_s=${SECONDS}"
    echo "finished_utc=$(date -u +%Y-%m-%dT%H:%M:%SZ)"
  } > "$ATTEMPTS/api${ATTEMPT_API}.txt"
  cp "$PROGRESS" "$ATTEMPTS/api${ATTEMPT_API}-boot-progress.log" 2>/dev/null
  if [ -f instrument.log ]; then cp instrument.log "$ATTEMPTS/api${ATTEMPT_API}-instrument.log"; fi
  log "RESULT $outcome: $reason"
  exit "$code"
}

for apk in "$APP_APK" "$TEST_APK"; do
  if [[ ! -f "$apk" ]]; then
    echo "Missing $apk - the Gradle build did not produce it." >&2
    exit 2
  fi
done

rm -rf "$OUT" "$STATE"
mkdir -p "$OUT" "$STATE"
: > "$PROGRESS"

log "Attempt API ${ATTEMPT_API}; adb: $ADB"

# When did the emulator process come up? Normally the runner has already created the
# AVD, launched the emulator and waited for boot before running this script, so `ps`
# gives us the process start time. Persist it in .ci-state so a later kill can still
# be attributed (boot never completed vs booted then hung).
if EMU_START_EPOCH="$(emulator_start_epoch)"; then
  echo "$EMU_START_EPOCH" > "$STATE/emu-start-epoch"
  log "Emulator process up since $(( $(date -u +%s) - EMU_START_EPOCH ))s before this script started (AVD setup + boot happen before the script runs)"
else
  EMU_START_EPOCH=""
  log "Emulator process (qemu-system) not found via ps; boot start time unknown"
fi

log "Starting wait-for-device"
timeout 90 "$ADB" wait-for-device || log "adb wait-for-device did not return within 90s (polling boot_completed anyway)"

log "Waiting up to ${BOOT_TIMEOUT}s for sys.boot_completed=1"
deadline=$(( $(date +%s) + BOOT_TIMEOUT ))
last=""
boot=""
while :; do
  boot="$("$ADB" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')"
  if [[ "$boot" == "1" ]]; then
    BOOTED_EPOCH="$(date -u +%s)"
    # Survives a later runner kill, so the summary can still tell a slow boot
    # apart from a boot that completed and then hung in the test phase.
    echo "$BOOTED_EPOCH" > "$STATE/booted-epoch"
    if [ -n "$EMU_START_EPOCH" ]; then
      boot_note="$(( BOOTED_EPOCH - EMU_START_EPOCH ))s after the emulator process started, $(( BOOTED_EPOCH - SCRIPT_START ))s after this script started"
      [ "$(( BOOTED_EPOCH - EMU_START_EPOCH ))" -lt 0 ] && boot_note="unknown (clock skew)"
    else
      boot_note="emulator process start unknown"
    fi
    log "Boot completed (${boot_note})"
    break
  fi
  if (( $(date +%s) >= deadline )); then
    "$ADB" devices -l 2>&1 | tee -a "$PROGRESS"
    finish boot-timeout "emulator did not finish booting within ${BOOT_TIMEOUT}s (sys.boot_completed='${boot}')" 3
  fi
  if [[ "$boot" != "$last" ]]; then
    log "sys.boot_completed='${boot}' (still booting)"
    last="$boot"
  fi
  sleep 5
done

# Record which system image produced the screenshots.
{
  echo "sdk=$("$ADB" shell getprop ro.build.version.sdk 2>/dev/null | tr -d '\r')"
  echo "release=$("$ADB" shell getprop ro.build.version.release 2>/dev/null | tr -d '\r')"
  echo "fingerprint=$("$ADB" shell getprop ro.build.fingerprint 2>/dev/null | tr -d '\r')"
  echo "abi=$("$ADB" shell getprop ro.product.cpu.abi 2>/dev/null | tr -d '\r')"
} > "$OUT/emulator-info.txt"
log "Image: $(tr '\n' ' ' < "$OUT/emulator-info.txt")"

log "Keeping the screen awake and dismissing the keyguard"
"$ADB" shell svc power stayon true >/dev/null 2>&1 || true
"$ADB" shell input keyevent KEYCODE_WAKEUP >/dev/null 2>&1 || true
"$ADB" shell wm dismiss-keyguard >/dev/null 2>&1 || true
"$ADB" shell input keyevent 82 >/dev/null 2>&1 || true
"$ADB" shell input keyevent 3 >/dev/null 2>&1 || true # Home, so the launcher is in front before the test launches

log "Installing app APK"
if ! timeout "$INSTALL_TIMEOUT" "$ADB" install -r "$APP_APK"; then
  finish install-failed "app APK install did not complete within ${INSTALL_TIMEOUT}s or was rejected" 4
fi
log "Installing instrumentation APK"
if ! timeout "$INSTALL_TIMEOUT" "$ADB" install -r -t "$TEST_APK"; then
  finish install-failed "instrumentation APK install did not complete within ${INSTALL_TIMEOUT}s or was rejected" 4
fi

log "Clearing app data (fresh-install state)"
if ! "$ADB" shell pm clear "$PKG"; then
  finish install-failed "adb shell pm clear failed after a successful install" 4
fi

# From here on the emulator is known-good: failures are the app's or the test's.
mkdir -p "$STATE" && touch "$STATE/boot-ok"

log "Running ScreenshotTest (timeout ${INSTR_TIMEOUT}s)"
timeout "$INSTR_TIMEOUT" "$ADB" shell am instrument -w \
  -e class "${PKG}.ScreenshotTest" \
  "${TEST_PKG}/${RUNNER}" 2>&1 | tee instrument.log
status=${PIPESTATUS[0]}

# `am instrument` can exit 0 even when the test failed, so also treat the known
# failure markers in its output as a nonzero status.
if [[ "$status" -eq 0 ]] && grep -qE 'FAILURES!!!|INSTRUMENTATION_FAILED|Process crashed|shortMsg=' instrument.log 2>/dev/null; then
  log "instrument.log contains a failure marker (FAILURES!!! / INSTRUMENTATION_FAILED / Process crashed / shortMsg=) although am instrument exited 0"
  status=1
fi

# Keep the device-side diagnostics beside the screenshots: full logcat, the crash
# buffer, and a final full-screen frame captured by the emulator itself.
log "Saving logcat, crash buffer and final screen to $OUT"
timeout 45 "$ADB" logcat -d -v threadtime > "$OUT/logcat.txt" 2>/dev/null || true
timeout 45 "$ADB" logcat -d -b crash -v threadtime > "$OUT/crash.txt" 2>/dev/null || true
timeout 45 "$ADB" exec-out screencap -p > "$OUT/final-screen.png" 2>/dev/null || true
log "Saved $OUT/logcat.txt ($(wc -l < "$OUT/logcat.txt" 2>/dev/null | tr -d ' ') lines), $OUT/crash.txt ($(wc -l < "$OUT/crash.txt" 2>/dev/null | tr -d ' ') lines), $OUT/final-screen.png ($(wc -c < "$OUT/final-screen.png" 2>/dev/null | tr -d ' ') bytes)"

log "Pulling screenshots from the app's private storage"
# The debug build is debuggable, so `run-as` can read files/screenshots/*.png, report.txt
# and observations.txt (per-interaction timings + per-screenshot layout audits).
files="$("$ADB" shell run-as "$PKG" ls files/screenshots 2>/dev/null | tr -d '\r')"
for f in $files; do
  case "$f" in
    *.png|report.txt|observations.txt)
      "$ADB" exec-out run-as "$PKG" cat "files/screenshots/$f" > "$OUT/$f"
      "$ADB" shell run-as "$PKG" rm -f "files/screenshots/$f" >/dev/null 2>&1 || true
      ;;
  esac
done

# The test's own step report (one PASS/FAIL line per step) goes into the progress log too,
# so it shows up in the run summary and stays readable even when the test failed.
if [ -s "$OUT/report.txt" ]; then
  log "ScreenshotTest step report:"
  sed 's/^/    /' "$OUT/report.txt" | tee -a "$PROGRESS"
fi
if [ -s "$OUT/observations.txt" ]; then
  log "ScreenshotTest observations: $OUT/observations.txt ($(wc -l < "$OUT/observations.txt" | tr -d ' ') lines: per-interaction timings, scroll animation samples, per-screenshot layout audits)"
fi

# Keep the instrument log beside the PNGs so a failed run is debuggable from the artifact.
if [ -f instrument.log ]; then cp instrument.log "$OUT/instrument.log" 2>/dev/null; fi

count=$(find "$OUT" -name '*.png' -size +0c | wc -l | tr -d ' ')
log "Collected $count screenshot(s) in $OUT"
ls -la "$OUT" | tee -a "$PROGRESS"

if [[ "$status" -eq 124 ]]; then
  finish test-timeout "ScreenshotTest did not finish within ${INSTR_TIMEOUT}s ($count screenshot(s) captured before the timeout)" 124
fi
if [[ "$status" -ne 0 ]]; then
  # Pull the most useful line out of the instrumentation output for the summary.
  detail="$(grep -m1 -E 'AssertionFailedError|ComparisonFailure|junit\.framework|INSTRUMENTATION_FAILED|Process crashed|shortMsg|Exception|Error:' instrument.log 2>/dev/null \
            | tr -d '\r' | sed 's/^[[:space:]]*//; s/[[:space:]]\{2,\}/ /g' | cut -c1-240)"
  finish test-failed "instrumentation exit code ${status}${detail:+ — ${detail}}" "$status"
fi
if [[ "$count" -eq 0 ]]; then
  finish no-screenshots "the test passed but produced no PNG files" 1
fi
finish success "captured ${count} screenshot(s) in ${SECONDS}s" 0
