# Performance Review — November 9 and 10, 2026

Review of the evdev → JNI/Binder → engine queue → touch composition →
watchdog → pipe → injector pipeline, along with the camera, transitions, overlays, editor,
performance monitor, and Flutter lifecycle. Previous local changes were preserved.

## Changes Applied

| Area | Issue Found | Change |
| --- | --- | --- |
| C++ Capture | The reader woke up every 100 ms when there was no input; the watchdog checked the lease every 25 ms. | Waits until the lease expires or the movement batch deadline is reached. `eventfd` preserves immediate responses to stop and frequency changes. The independent watchdog continues releasing devices even if the callback becomes blocked. |
| Injector Pipe | Every send and ACK woke up the watchdog, even when extending or canceling its deadline. | It now wakes up when starting from an idle state or when an expiration deadline is moved earlier. Per-operation limits and termination of a blocked worker are preserved. |
| Trusted Cursor | A `Runnable` for every position could accumulate visual work with fast mice. | A mailbox stores the latest position and allows one pending delivery per frame, validated against the cursor token. Clicks and contacts retain their existing processing path and order. |
| App Cursor | Repeated animation invalidations for every movement. | A single pending drawing callback; identical positions are skipped, and the callback is canceled when the view is detached. Colors are prepared when the view is created. |
| Generic Camera | A wake-up every 350 ms even when no finger was active, before the first movement, or after an inactivity timeout. | Suspended when there is no contact or pending reset. Timing phase, inactivity timeout, and 15 ms reset are preserved. Free Fire retains its own policy. |
| Touch Composition | Iterator-based searches for every sample and MOVE events being sent when all contacts returned to their previously submitted positions within the batch. | Indexed lookup and suppression of that redundant MOVE. Every sample is still integrated, and contact changes continue flushing pending movement. |
| Injection Worker | Temporary array used to validate actions and `TouchFrame` copied for every MOVE. | Direct validation and reuse of the received frame to maintain the state of the accepted MOVE. |
| Windows and Drags | Relayout and visual refresh even when the final pixel position had not changed. | The bubble, menu, and monitor now update only when the position changes. Snapshots that only change their image no longer trigger backend relayout. |
| Editor | Lists, tuples, points, rectangles, and temporary metrics generated while drawing markers. | Reusable geometry, cached key labels, and direct drawing. |
| FPS Monitor | Every visibility toggle created an executor; a blocked Binder call could survive after the monitor was closed. | A single reusable execution path, at most one sample in flight, the latest valid target, and one pending delivery. The thread expires after 10 seconds without work; future tasks are canceled when hidden. |
| Flutter Activation | The timer continued waking up in the background even though it avoided querying the backend. | It is canceled when the app leaves the foreground and recreated when it returns. |
| Latency Diagnostics | Growing `Int` counters and interpreting the 512-sample buffer as though it supported up to 2048 samples, adding zeros as the copy grew. | Ring buffers with indices and sizes bounded by their actual capacity. Primitive array sorting operates on snapshots taken outside the engine lock. |

These savings describe operations eliminated from the code. They do not represent a measured reduction in input-to-photon latency, power consumption, or temperature.

## Processes, Queues, and Tasks Preserved

- The app retains the engine worker; the shell process hosts capture and the watchdog, while the injector keeps its separate process. This separation supports permissions, recovery, and input release if a consumer fails.
- The engine queue supports 256 entries; each movement batch supports up to 256 samples. Optional latency logging uses 4096 slots and stops after a maximum of 60 seconds. No unbounded history was found in these paths.
- The host maintains additional callback/sample limits before main; reaching these limits stops capture instead of accumulating input indefinitely.
- Macros, repetition, cadence, and cursor actions retain bounded tasks and cancellation when they finish or the session changes. No bursts were added to replay missed repetition intervals.
- Focus/context, generation, pointer mode, capture identity, per-delivery ACKs, and the recovery journal checks are preserved. The direct camera path still does not advance a pending key or button on main.
- Periodic window queries and overlay checks remain necessary while these features are in use. WMS queries already suspend their dumps when demand expires. The FPS monitor queries SurfaceFlinger only while visible; displaying it intentionally incurs additional overhead.

## Verification

Test cases were added for camera behavior without contact, pending reset, and timing phase; 10,000 touch batches returning to their original positions; 100,000 cursor positions; latency buffers after multiple wraparounds and resets; and 1,000 monitor visibility toggles with one blocked sample. Older deliveries, cancellation, exceptions, and Flutter pause/resume are also tested.
Results from the initial optimization stage, before subsequent UI, session shutdown, and looped repetition changes:

- `scripts/Build.ps1 -Release`: completed successfully; includes Flutter analysis, tests, Android lint, and APK build.
- Flutter: analysis completed without issues and **81 tests passed**.
- JVM: **858 tests, zero failures, and zero skipped tests** in the reports from the modules checked by the script; Gradle reused tasks that were still up to date.
- Python tools: **21 tests passed**; architecture checks and production ABI JSON validation passed.
- C++: **16 checks passed** using g++ on Debian/WSL. These include actual waiting, stopping, renewal, expiration without a consumer, and stopping before waiting. The harness also passed 25 consecutive runs without failures.
- Release APK built for all three configured architectures. All **15 native libraries** passed verification, including the 16 KB page-size requirement for 64-bit architectures.
- `git diff --check`: passed.

APK: `build/app/outputs/flutter-apk/app-release.apk`. Logs from the complete run and harness: `build/performance-release-build.log` and `build/performance-native-tests.json`. An initial lint attempt found unescaped Windows paths in `android/local.properties`; the official script normalized them, and the final lint run passed.

### Subsequent Update Verification

The local build incorporating the session shutdown and UI improvements, along with the repetition loop, passed **103 Flutter tests** and **901 JVM tests**, with zero failures or skipped tests in the module reports. `scripts/Build.ps1 -Release` completed analysis, tests, lint, and APK generation; the ABI JSON guard inspected 139 classes. A clean build and the same checks also completed successfully with the new `dev.uwumouse.app` application ID for version 0.3.4. All 16 C++ capture checks passed again using g++ on Debian/WSL.
The APK was installed on the phone, and the repetition loop was tested using a temporary in-memory profile and the independent InputLab receiver. It continued after the input was released, the one-second timer expired, stopped after another press, and was canceled when the app was paused. The receiver recorded **47 touch events**, zero sequence errors, and zero pending contacts. The engine finished with no active repetition tasks; saved profiles were preserved, and the temporary laboratory app was removed.
This was synthetic input through the actual compositor and injector, not a multi-hour gaming session or an input-to-photon latency measurement.

## Pending Physical Validation

### Reversible Camera and Input Under Load: 0.3.6+44

The November 10 review found a residual of approximately 3.97 touch pixels in a `+100, -100` Free Fire input pair, caused by per-sample approximation of a position-dependent gain. Reversible curve integration and compensated summation eliminate this residual for supported inputs. The first sample after confirming DOWN is also consumed, including when returning from Suspend. Stored sensitivity is not modified; large-report processing differs from the previous approximation.
Individual samples now use the same direct admission path as batches, without per-sample arrays. Under load, the consumer combines up to 256 contiguous samples without crossing controls, mode, or generation boundaries. The camera discards movement older than 100 ms based on its `CLOCK_MONOTONIC` timestamp, preserves recent samples, and clears precision history without releasing M1. Age logs have fixed capacity and distinguish expired samples from invalid timestamps.
`scripts/Build.ps1 -Release` completed analysis, **103 Flutter tests and 932 JVM tests**, lint for all modules, APK generation, ABI JSON validation for 143 classes, and 16 KB alignment checks.
A harness for the current controller processed **36 million samples**, with two virtual hours per test case at 250/1000 Hz, batch sizes of 1/4, and precision both enabled and disabled. Batches produce identical final coordinates. Opposing pairs of 1, 10, 100, and 400 units produced zero touch residual; saturation, inversion, and renewal were also verified.
This is an algorithm simulation on a computer, without Android scheduling, temperature, or input-to-photon latency.
On the Samsung Android 14 device with DeX connected, the `labCamera` diagnostic used a RAM profile and the independent InputLab receiver on screens **0 and 2**. Each test received **23 events**, with up to three contacts, zero errors, and zero pending contacts.
Transition markers confirmed the exact return after opposing input pairs and batches, the rejection of a 300 ms-old sample, and camera renewal with the joystick stationary. This sequence was not injected into a game, and saved profiles were not modified.
Private evidence is stored in `evidence/camera-0.3.6/`; local validation results are available in `build/camera-optimized-final-validation.log` and `build/camera-optimized-results.jsonl`.

### Custom Resolution: 0.3.7+45

The System settings adjustment uses cold WMS operations, outside the injector monitor. It does not add resolution queries to the camera, drawing, or input loop. The app and backend retain at most one operation in flight and a bounded amount of pending work; their workers expire after ten seconds without work.
The form does not retain closed views while waiting for a result. Since version 0.3.8+46, this feature resides in System: it releases capture while editing and does not launch another Activity.
The release build completed **103 Flutter tests and 964 JVM tests**, including 32 new resolution tests using simulated WMS access, processes, and journal operations. These cover verification, rollback, reused identity, previous overrides, external changes, and admission while contacts/keys/capture are pending, as well as shutdown of legacy producers and partial restoration.
Lint, architecture checks, ABI JSON validation for 143 classes, and native library alignment also passed.
The framework test suite now includes an eleventh test that modifies only one app-owned virtual display, restores its size, and verifies that neither the primary display nor another virtual display changes.

### Extended Gaming Sessions

The review and automated tests do not certify stability over several hours. An extended gaming session still needs to be performed using the optimized APK and the same profile, polling frequency, peripherals, and thermal conditions, comparing equivalent intervals with the FPS monitor enabled and disabled.
It is advisable to record CPU and memory usage of the app's own processes, thread count, queue depth and age, IPC percentiles, capture renewals, and contact state.
The existing scripts `scripts/Measure-OwnProcesses.ps1`, `scripts/Measure-InputLatency.ps1`, and `scripts/Measure-NativeCaptureRate.ps1` allow bounded observations; their internal percentiles do not measure mouse-to-photon latency.
During that session, the following scenarios should be checked:

- Long pauses.
- Simultaneous WASD/M1/M2 input.
- Camera/cursor switching.
- Menu interactions.
- Saving/canceling edits.
- Loss of focus.
- Peripheral disconnection.
- Shutdown with no pending contacts.

The installation and brief repetition test described above do not replace this extended observation.