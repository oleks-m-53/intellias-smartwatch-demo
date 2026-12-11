---
title: 'Finish: brand colour, keep-screen-on, Q2 cases, demo script, final build 1.0.0'
type: feature
ticket: '3'
created: '2026-12-11'
status: built
baseline_revision: 'e486cdaadbfbe5fcf471bc8d532727ffa40d3222'
route: full
route_source: auto
risk: high
review: quick
review_source: pinned
lenses_ran: [quick]
review_loop_iteration: 0
context: [docs/brief.md]
---

<frozen-after-approval reason="human-owned intent — do not modify unless human renegotiates">

## Intent

**Traces:** REQ-21, REQ-22, REQ-23, REQ-24, REQ-25, REQ-26, REQ-27, REQ-28, REQ-29, REQ-30; INV-1, INV-2, INV-3, INV-4, INV-5, INV-6, INV-7, INV-8, INV-9, INV-10, INV-11, INV-12, INV-13, INV-14; OKR-1

**Problem:** The screens use the default Wear colours with no brand, the watch can dim mid-demo, a reopened app may keep an old scroll position on the watch, and the presenter has no demo script.

**Approach:** Add one brand colour constant from which the Wear Material 3 colour scheme is derived, plus a small "Intellias" header on the question screen. Keep the screen on with Compose's `Modifier.keepScreenOn()`. Every time the activity comes back after being stopped, rebuild the screen from storage, so the result screen opens at the top. Write the Ukrainian demo script, align the install guide with the final app, and ship versionCode 3 / 1.0.0.

## Boundaries & Constraints

**Always:** INV-1, INV-2, INV-3, INV-4, INV-5, INV-6, INV-7, INV-8, INV-9, INV-10, INV-11, INV-12, INV-13, INV-14. No new dependency or catalog entry. No permission, no network, no Google Play services (C1 to C5 unchanged). Brand colour value marked as a placeholder. App label "Intellias Demo" and application id unchanged, each defined once. Every new visible text in `strings.xml`. Question and confirmation texts, faces and 52 dp buttons unchanged. versionCode 3, versionName "1.0.0".

**Decision (2026-12-11, owner):** (1) "Change" also clears the stored answer, so the next opening shows the question; the presenter taps Change and presses the side button before the demo. This replaces story 2's rule that Change kept the stored answer until a new tap. (2) The brand colour is defined once in `res/values/colors.xml`; the Kotlin theme file reads it and derives the Wear Material 3 scheme, and the launcher icon background uses the same resource, so one edit restyles icon and screens.

**Never:** logo files or image assets; names, client, engagement context, IPs, serials or pairing codes in any file, commit or PR; navigation library, Horologist, DataStore, lifecycle-compose or any added library; ambient-mode support (`AmbientLifecycleObserver`), tiles, complications; claiming any status beyond "built, run on emulator"; the rehearsal on the watch (REQ-30 is recorded by the owner after install).

## I/O & Edge-Case Matrix

| ID | Scenario | Input / State | Expected Output / Behavior | Error Handling |
|----|----------|--------------|---------------------------|----------------|
| REQ-21 | Brand | Any screen | Buttons, cards and headers use colours derived from the one constant; "Intellias" above the question | No error expected |
| REQ-23 | Screen on | App in foreground past the screen timeout | Screen stays awake | No error expected |
| REQ-24 | Reopen after scroll | Scroll to Today, side button, open from app list or recents | Result screen at the top | No error expected |
| REQ-24 | Reopen after force-stop | Force-stop, launch | Same screen as storage says | No error expected |
| REQ-16 | Change then reopen | Tap Change, side button, launch | Question screen; stored answer removed | No error expected |
| REQ-25 | Ambient / sleep | Sleep the watch, wake it | Complete screen, no blank screen | No crash |
| REQ-26 | Missing data | `pm clear`, launch | Question screen | No error expected |
| REQ-26 | Unreadable data | Garbage XML, wrong type, unknown key | Question screen | Caught, no crash |

</frozen-after-approval>

## Code Map

- `app/src/main/java/com/intellias/watchdemo/WatchDemoApp.kt` -- `WatchDemoApp(store)` lines 56-82: `MaterialTheme {}` at 67 takes the derived scheme; `QuestionScreen` 84-116 gets the header; `ResultScreen` 118-227 keeps its list, `ListHeader`s 133 and 189 take the brand header colour. `rememberTransformingLazyColumnState()` (122) is saveable: that is why an activity that survives keeps the old scroll position.
- `app/src/main/java/com/intellias/watchdemo/MainActivity.kt` -- 7-12; `setContent` is where the restart key wraps `WatchDemoApp`.
- `app/src/main/java/com/intellias/watchdemo/AnswerStore.kt` -- `load()` already returns null on missing or unreadable data; reuse unchanged.
- `app/src/main/res/values/colors.xml` -- launcher icon colours `ic_launcher_background` #1E3A5F, `ic_launcher_face`; referenced by `res/mipmap-anydpi/ic_launcher.xml` and `res/drawable/ic_launcher_foreground.xml`.
- `app/src/main/res/values/strings.xml` -- add the header text; keep existing strings byte-identical.
- `app/build.gradle.kts` -- lines 15-16 version fields; line 12 the only application id.
- `docs/presenter/install.uk.md` -- step 7 (lines 78-84) says the question appears, but after `install -r` the saved answer stays (line 76); line 10 says "крок 6" where connecting is step 5.
- APIs verified 2026-12-11: developer.android.com "Keep the screen on" recommends `Modifier.keepScreenOn()` for Compose (Compose UI 1.9+); the resolved Compose UI is 1.10.0 and contains `androidx.compose.ui.KeepScreenOnKt`. Wear M3 1.7.2 `ColorScheme` has primary, primaryDim, primaryContainer, onPrimary, onPrimaryContainer, secondary/tertiary families, surfaceContainerLow/-/High, onSurface, onSurfaceVariant, outline, outlineVariant, background, onBackground, error family.

## Tasks & Acceptance

**Execution:**
- [x] `app/src/main/res/values/colors.xml` -- add `brand` with a comment `PLACEHOLDER: replace with the approved brand colour`, initial value a mid blue readable on black (e.g. `#FF4C8DFF`); `ic_launcher_background` becomes `@color/brand`. -- REQ-21, INV-8
- [x] `app/src/main/java/com/intellias/watchdemo/BrandTheme.kt` -- new. `@Composable brandColorScheme()` reads `colorResource(R.color.brand)` and derives with `lerp` and `luminance()`: primary, primaryDim, primaryContainer, on-colours by luminance, surfaceContainerLow/-/High tinted from black. The only Kotlin place that knows the brand. -- REQ-21, INV-8
- [x] `app/src/main/java/com/intellias/watchdemo/AnswerStore.kt` -- add `clear()` removing both keys with `commit()`. -- decision 1
- [x] `app/src/main/java/com/intellias/watchdemo/WatchDemoApp.kt` -- `MaterialTheme(colorScheme = brandColorScheme())`; `Modifier.keepScreenOn()` on the root; small "Intellias" text in `colorScheme.primary` above the question; list headers in the primary colour; `onChange` calls `store.clear()` before showing the question. -- REQ-21, REQ-23, REQ-16
- [x] `app/src/main/java/com/intellias/watchdemo/MainActivity.kt` -- a restart counter incremented in `onRestart()`; `key(counter) { WatchDemoApp(store) }` so each return rebuilds state from storage and a new list state starts at the top. -- REQ-24, REQ-25
- [x] `app/src/main/res/values/strings.xml` -- `brand_header` "Intellias".
- [x] `app/build.gradle.kts` -- versionCode 3, versionName "1.0.0".
- [x] `docs/presenter/demo-script.uk.md` -- new, one page, Ukrainian: before the demo (charged, app opens on the question), the taps in order, rehearsal and preparation (open, tap "Change", side button, so the app opens on the question), and three "if" cases: watch sleeps, app not in the list, unexpected screen (close and reopen). No names, client or engagement details.
- [x] `docs/presenter/install.uk.md` -- fix step 7 (question, or the saved answer with "Change" after an update; tap Change to start from the question), the step 5 reference, and anything else that no longer matches; structure unchanged.
- [x] `docs/screenshots/story-3-question.png`, `story-3-result.png`, `story-3-today.png`, `story-3-reopen-top.png` -- emulator captures, embedded in the PR body.

**Acceptance Criteria:**
- REQ-21, INV-8: The brand colour shall be defined once in `colors.xml`; changing it shall restyle buttons, cards, headers and the launcher icon background.
- REQ-16: WHEN the presenter taps Change, the app shall remove the stored answer and show the question.
- REQ-22: The application id and the label shall each appear in exactly one source place.
- INV-2, INV-3: The merged debug manifest shall contain 0 `<uses-permission>`.
- INV-9, INV-10: The screenshots shall show nothing clipped by the round edge; the code shall contain no `px` sizes.
- INV-11: `am start -W` cold TotalTime shall be in the PR as emulator-indicative.
- INV-13, INV-14: versionCode shall be 3; the PR title, body, commits and files shall pass the public repository rules; the body shall contain `Closes #4`.
- The PR shall report "built, run on emulator" and the APK path, and never claim the app works on the watch.

## Implementation Notes

- APIs checked in the resolved jars with `javap` before use: `androidx.compose.ui.KeepScreenOnKt.keepScreenOn(Modifier)` (Compose UI 1.10.0); Wear M3 1.7.2 `ColorScheme(...)` constructor with defaulted parameters for every role; `ListHeader(modifier, backgroundColor, contentColor, contentPadding, transformation, content)`; `AppScaffold(modifier, ...)`; `lerp` and `luminance` in `androidx.compose.ui.graphics.ColorKt`. No dependency or catalog entry added.
- Brand: `R.color.brand` `#FF4C8DFF` (placeholder comment) in `colors.xml`; `ic_launcher_background` is `@color/brand`. `BrandTheme.kt` derives primary (the brand), primaryDim (25 % towards black), primaryContainer (60 % towards black), on-colours black or white by luminance (crossover 0.18), secondary and tertiary families equal to the primary family, and surfaceContainerLow/-/High as 18/24/30 % brand over black. Neutral roles keep the Wear defaults. Check with a dark brand (`#FF1E3A5F`, temporary, reverted): screens and button restyle, button text switches to white, list headers become hard to read, as Design Notes expect.
- Build: `./gradlew assembleDebug` BUILD SUCCESSFUL, no compiler warnings; `aapt2 dump badging`: versionCode 3, versionName 1.0.0. Merged debug manifest: 0 `uses-permission`. No `px` in `app/src/main`. Application id only in `app/build.gradle.kts` line 12 (`namespace` on line 7 is the code namespace); label only in `strings.xml`.
- Emulator (Wear OS 6, API 36, 454x454, density 320). Cold `am start -W` TotalTime 416 to 439 ms over five launches (emulator-indicative only). Full scenario: question with "Intellias" above it, tap writes `good`/`2026-12-11`, confirmation, swipe and rotary to Today (both cards), `KEYCODE_HOME` shows the watch face.
- Screen on: timeout set to 15 s, app open 25 s: `mWakefulness=Awake`; watch face 25 s: `Dozing`; timeout restored to its previous value.
- Reopen: scroll to Today, Home, launcher intent: `LaunchState: HOT`, same activity record (the Samsung-like path through `onRestart()`), result at the top. Scroll to Today, Home, `am kill` (process ended in the background, activity restored with saved state): result at the top (see Plan Change Log). `KEYCODE_APP_SWITCH` has no effect on this emulator, so recents was not exercised.
- Ambient: `KEYCODE_SLEEP` for 5 s and for 30 s, then `KEYCODE_WAKEUP`: the activity stays RESUMED on the emulator and shows the complete screen it had; no crash entry for the app. (The crash buffer held one entry from the emulator's own sensors HAL, a system process.)
- Change: tap Change: prefs file is `<map />`, the question shows; Home then launch, and force-stop then launch: the question.
- Data: `pm clear`, garbage file, `<int name="answer">`, unknown key `great`: the question each time, process alive; valid `okay` control: the result with Change. No crash entries for the app.
- INV-9: nothing clipped at font scale 1.0 and 1.24 on the question, result and Today screens; font scale restored to 1.0. Launcher icon in the app list shows the brand background.
- Regression after the last code change (final APK): fresh install shows the question; tap stores `good`; rotary to Today; Home and launch (HOT) and `am kill` then launch both open at the top; force-stop then launch shows the result; Change empties the prefs and shows the question, also after Home and launch; garbage file shows the question; 0 crash entries for the app.
- Screenshots: `docs/screenshots/story-3-question.png`, `story-3-result.png`, `story-3-today.png`, `story-3-reopen-top.png`.
- Review patches (2026-12-11): surfaceContainerLow/-/High are now the Wear default surfaces with 15 % brand (`lerp(defaults.surfaceX, brand, 0.15f)`, `defaults = ColorScheme()`), no longer brand over black, so the face buttons and cards keep story 1's brightness and stay visible with a dark brand. The `colors.xml` comment now says the icon face stays white, so the approved brand colour must be dark enough for a white face. Demo script: swiping is the instruction and the touch bezel an optional alternative (step 5 and the missing-app row); the sleeping-watch row says the answer shows at the top after waking. Install guide: Wi-Fi note says step 4 or 5; new failure row for the screen going dark while the app is open. Rebuilt (`assembleDebug` BUILD SUCCESSFUL, no warnings); question, result and Today screenshots retaken on the emulator; no crash entries.

## Plan Change Log

- 2026-12-11 — `MainActivity` also keeps the counter in `onSaveInstanceState` and starts at the saved value plus one in `onCreate`. Found on the emulator: with only the `onRestart()` counter, an activity recreated after its process was ended in the background starts at 0 again, matches the key its saved state was written under, and restores the old scroll position (reproduced with `am kill`: Today stayed in view). With the change the same case opens at the top. Within the plan's intent (REQ-24: every return rebuilds from storage); storage is the source of truth since Change clears it, so discarding the saved Compose state loses nothing.
- 2026-12-11 — The answer state in `WatchDemoApp` uses `remember` instead of `rememberSaveable`: with the counter above, every return and every recreation gets a new key, so saved state was never restored and the old comment no longer held.
- 2026-12-11 — `install.uk.md` step 7 also gained a one-line screen-on check (sub-item 4) and a pointer to the demo script; structure unchanged.

## Review Triage Log

Pass 1 (lens: quick), 6 findings: high 0, medium 2, low 4, false 0, maybe-false 0. All routed to patch, applied by the implementer, rebuilt and re-checked by the build lead.

| # | Finding | Verdict | Route | Evidence |
|---|---------|---------|-------|----------|
| 1 | Demo script tells the presenter to rotate a bezel; the Galaxy Watch7 (non-Classic) has no physical rotating bezel | medium | patch | Brief target is SM-L310; swiping is now the instruction, the touch bezel an optional alternative, in step 5 and the missing-app row. |
| 2 | Install step 7 item 4 (screen stays on) has no remedy row (REQ-28) | low | patch | Failure table row added: screen goes dark while the app is open. |
| 3 | Install line 10 points to step 5 only; pairing in step 4 fails first on an isolated Wi-Fi | low | patch | Now "крок 4 або 5". |
| 4 | `colors.xml` comment claims one edit restyles the icon, but the icon face stays fixed white | low | patch | Comment now says the brand colour must be dark enough for a white face; no code change. |
| 5 | Containers lerped from black vanish with a dark brand and made the faces darker than story 1 | medium | patch | Containers now `lerp(defaults.surfaceContainer*, brand, 0.15f)`; screenshots retaken, faces back to story 1 brightness with a blue tint. |
| 6 | Waking after sleep mid-demo shows the result at the top; the demo script did not say so | low | patch | Behaviour is the approved design; one sentence added to the "Годинник заснув" row. |

## Design Notes

- Restart key instead of resetting scroll inside the list: one mechanism covers the side button, recents and wake from sleep, and gives the same result whether Wear keeps the activity alive (Samsung) or recreates it (emulator). `onRestart()` runs only after a stop, so the first launch is untouched.
- Derived scheme, not a hand-picked palette: one value restyles everything. On-colours are chosen by luminance, so an approved dark brand colour still gives readable button text; headers in a very dark brand colour would need a lighter variant, which is a one-line change in the same file.
- Faces stay tonal buttons; their container takes the brand-tinted surface colour, so they change with the brand without changing story 1's look.
- No unit tests: no test dependency exists and adding one breaks "no new dependency"; the matrix is checked on the emulator.

## Verification

**Commands:**
- `echo $JAVA_HOME $ANDROID_HOME; $ANDROID_HOME/emulator/emulator -list-avds` -- expected: both set, `Wear_OS_Large_Round` (API 36). Passed at planning.
- `$ANDROID_HOME/emulator/emulator -avd Wear_OS_Large_Round &`, then `adb shell getprop ro.build.version.sdk` -- expected: 36
- `./gradlew assembleDebug` -- expected: BUILD SUCCESSFUL; `aapt2 dump badging` shows versionCode 3, versionName 1.0.0
- `grep -c uses-permission app/build/intermediates/merged_manifests/debug/*/AndroidManifest.xml` -- expected: 0
- `adb install -r …/app-debug.apk`; `adb shell am start -W -n com.intellias.watchdemo/.MainActivity` -- expected: Success, TotalTime
- Full scenario: launch, tap a face, read confirmation, swipe and rotary to Today, `KEYCODE_HOME` -- expected: watch face
- Screen on: `adb shell settings put system screen_off_timeout 15000`, app open, wait 25 s, `dumpsys power | grep mWakefulness` -- expected: Awake; same on the watch face -- expected: Asleep or Dozing; restore the timeout
- Reopen: scroll to Today, `KEYCODE_HOME`, launch; also via recents (`KEYCODE_APP_SWITCH`, if the emulator supports it) -- expected: result at the top
- Ambient: `KEYCODE_SLEEP`, wait, `KEYCODE_WAKEUP` -- expected: complete screen; `adb logcat -b crash -d` empty
- Change: tap Change, `run-as … cat shared_prefs/watch_demo.xml` -- expected: no `answer` key; `KEYCODE_HOME`, launch -- expected: question
- Data: `pm clear`, then garbage file and `<int name="answer">` via `run-as` -- expected: question each time, process alive

