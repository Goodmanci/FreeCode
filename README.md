# My Finance

Offline-first personal finance app for Android (Java, no external UI libraries).
Package `com.myfinance.offline`, minSdk 24, targetSdk 34, versionCode 65 (`10.0-neo`).

The full changelog, theme notes and known limits are in [README.txt](README.txt).
Design/verification reference docs are in [docs/reference/](docs/reference/).

## Build

Requirements: JDK 17, Android SDK platform 34, build-tools 34.0.0, Gradle 8.2.
There is no `gradle-wrapper.jar` in the repo (AndroidIDE supplies Gradle locally), so use a
system Gradle 8.2 or let CI provision it:

```
gradle assembleDebug
```

## Tests

- JVM (Robolectric, no device): `gradle testDebugUnitTest`
- On a device/emulator: `gradle installDebug installDebugAndroidTest`, then
  `adb shell am instrument -w com.myfinance.offline.test/androidx.test.runner.AndroidJUnitRunner`

## Screenshots in CI

`.github/workflows/screenshots.yml` runs on every push to `main`/`master`, on pull requests
and on demand (Actions > Screenshots > Run workflow). It:

1. builds the debug and instrumentation APKs;
2. boots a Pixel 6 emulator on API 33 with `reactivecircus/android-emulator-runner`;
3. if API 33 never reaches the test phase (boot/install/launch failure), cleans up and
   retries once on API 34; failures after boot (test assertions) are not retried;
4. runs `ScreenshotTest` (Home, Budgets, Insights, Profile) via `scripts/capture-screenshots.sh`;
5. uploads the PNGs as the `android-screenshots` artifact, even if the run failed. The artifact
   includes `emulator-info.txt` (which SDK image was actually used) and `instrument.log`.

Manual runs (Actions > Screenshots > Run workflow) can pin the image to `33` or `34`, or leave
`auto` to try 33 then fall back to 34. Pinning `33` or `34` never falls back, so you can check
one image on its own.

### When a run fails

- The job's **Summary** tab starts with **Emulator attempts** — one line per image that ran, with
  its result, **boot time**, **emulator-process start-up** (the runner's AVD setup) and step time:
  `API 33 — FAILED (boot-timeout; emulator process up 12s after the step started, but boot never completed; step ended after 6m 12s of the 22m cap) — …` (died fast),
  `API 33 — FAILED (step-killed; boot took 2m 40s (emulator process up 14s after the step started); step ended after 21m 58s of the 22m cap) — …`
  (booted, then hung), or `API 34 — SUCCESS (boot took 1m 50s (emulator process up 11s after the step started); step ended after 3m 25s of the 22m cap) — …`.
  It says explicitly when both images failed. **Boot time** is measured from when the emulator
  (`qemu-system`) process came up to the moment `sys.boot_completed` flips to 1 — the runner's AVD
  creation and emulator launch (step start → process start) are excluded and reported separately as
  "emulator process up <n> after the step started". The step time is the rest, shown only as
  context for the 22-minute cap. Each attempt writes `attempts/api<N>.txt` (outcome, reason,
  `boot_s`, `avd_s`, `step_s`) plus copies of its own progress/instrument logs, so the 33 failure
  reason survives the 34 fallback.
- The same Summary tab also shows the tail of `instrument.log` and of the emulator
  boot/logcat capture (`emulator-boot.log`) inline — no download needed.
- A small **`failure-logs`** artifact holds the full `logs/` directory.
- On same-repo pull requests the same tails are posted as a single, updated PR comment.
- The full emulator-runner step log is still on the run page under the "Boot emulator and capture
  screenshots" steps.

Timeouts: each emulator step is capped at 22 minutes and the capture script has its own watchdogs
(6 min boot wait, 150 s per APK install, 5 min test run) that write a timestamped reason to
`boot-progress.log`. A timed-out step counts as a failure, so the log collection, summary, artifact
and PR comment still happen; the 65-minute job timeout is only a last-resort backstop.

KVM is only available on GitHub-hosted Linux runners for **public** repositories. For a
private repo, either make it public or point the job at a self-hosted Linux runner with KVM.
