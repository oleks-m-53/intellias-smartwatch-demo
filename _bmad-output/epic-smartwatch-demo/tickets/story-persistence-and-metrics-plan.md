---
title: 'Persistence and metrics: stored answer, reopen with Change, scrolling metrics'
type: feature
ticket: '2'
created: '2026-12-11'
status: built
baseline_revision: 'e073fb343e18faae165532ac700200eb7e543b5f'
route: full
route_source: auto
risk: medium
review: quick
review_source: pinned
lenses_ran: [quick]
review_loop_iteration: 0
context: [docs/brief.md]
---

<frozen-after-approval reason="human-owned intent — do not modify unless human renegotiates">

## Intent

**Traces:** REQ-12, REQ-13, REQ-14, REQ-15, REQ-16, REQ-17, REQ-18, REQ-19, REQ-20; INV-1, INV-2, INV-3, INV-4, INV-5, INV-6, INV-7, INV-8, INV-9, INV-10, INV-11, INV-12, INV-13, INV-14

**Problem:** The answer lives only in memory, so a restart loses it, there is no way to repeat the demo, and screen 2 (steps and heart rate) does not exist.

**Approach:** Store the answer key and its date in SharedPreferences and read them once at startup; any missing or unreadable value means "no answer". After an answer, show one vertically scrolling `TransformingLazyColumn`: the saved answer, the confirmation, a "Change" button, then the demo metrics. Rotary scrolling comes from the list's built-in default behaviour.

## Boundaries & Constraints

**Always:** INV-1, INV-2, INV-3, INV-4, INV-5, INV-6, INV-7, INV-8, INV-9, INV-10, INV-11, INV-12, INV-13, INV-14. SharedPreferences through the Android SDK only. No new dependency or catalog entry. Demo values in one Kotlin definition. Every new visible text and number format in `strings.xml`. versionCode 2, versionName "0.2.0". 0 `<uses-permission>` in the merged manifest. Question and confirmation texts and the 52 dp faces from story 1 stay unchanged.

**Decision (2026-12-11, owner approved the plan with the recommended options):** (1) The date is stored but not shown; the result screen shows the face and its label with the confirmation. (2) A saved answer stays on screen whatever its date until "Change" is tapped; there is no daily reset.

**Never:** navigation library, Horologist, DataStore, Room, core-ktx, test dependencies; real sensor data, Health Services, any permission; network; brand colour, keep-screen-on, ambient-mode and reopen-from-ambient checks, install docs (story 3, "Finish"); logo files; release signing.

## I/O & Edge-Case Matrix

| ID | Scenario | Input / State | Expected Output / Behavior | Error Handling |
|----|----------|--------------|---------------------------|----------------|
| REQ-12 | Answer | Tap a face | Key and today's date written to prefs; result screen shown | No error expected |
| REQ-13, REQ-14, REQ-15 | Reopen | Force-stop then launch, or reboot then launch | Result screen: saved answer, confirmation, "Change" | No error expected |
| REQ-16 | Change | Tap "Change" | Question screen; prefs keep the old answer until a new tap overwrites it | No error expected |
| REQ-12 | Re-answer | Change, then tap another face | New key and date overwrite the stored ones | No error expected |
| REQ-17, REQ-18, REQ-19, REQ-20 | Scroll | Drag or rotary on the result screen | List scrolls to steps and heart rate from the one definition | No error expected |
| REQ-26 (Q2 data part) | Unreadable prefs | Prefs file is garbage XML, wrong value type, or an unknown key | Question screen | Caught, no crash |
| REQ-26 (Q2 data part) | Missing prefs | Fresh install | Question screen | No error expected |

</frozen-after-approval>

## Code Map

- `app/src/main/java/com/intellias/watchdemo/WatchDemoApp.kt` -- reuse `Face`, `faces`, `QuestionScreen` unchanged; replace `ConfirmationScreen()` with the result list; state is still `rememberSaveable` String?, but its initial value now comes from the store.
- `app/src/main/java/com/intellias/watchdemo/MainActivity.kt` -- creates the store and passes it into `WatchDemoApp`.
- `app/src/main/res/values/strings.xml` -- add new texts; keep existing ones byte-identical.
- `app/build.gradle.kts` -- lines 15-16 hold the version fields.
- `gradle/libs.versions.toml` -- unchanged. Wear Compose 1.7.2's `compose-material3` declares `compose-foundation` as an `api` dependency (checked in its `.module` file), so `androidx.wear.compose.foundation.lazy.*` is usable without a new entry.
- APIs verified on 2026-12-11 against developer.android.com "Lists" and "Rotary input" (Material 3 tabs) and the 1.7.2 jars: `TransformingLazyColumn(…, rotaryScrollableBehavior = …)` and `rememberTransformingLazyColumnState()` in foundation.lazy. `rememberTransformationSpec`, `transformedHeight`, `SurfaceTransformation`, `ListHeader`, `Button`, `Card`/`NonClickableCard` in material3. `ScreenScaffold(scrollState = …)` shows the scroll indicator. The docs say rotary scrolling is on by default inside `AppScaffold` + `ScreenScaffold` with a shared state, so no focus code is needed.

## Tasks & Acceptance

**Execution:**
- [x] `app/src/main/java/com/intellias/watchdemo/AnswerStore.kt` -- new. `class AnswerStore(context)` over prefs file `watch_demo`. `load(): SavedAnswer?` reads `answer` (String) and `answer_date` (ISO `LocalDate`), and returns null on a missing value or any `RuntimeException` (ClassCastException, DateTimeParseException). `save(key)` writes the key and `LocalDate.now()` with `commit()`. -- F3, Q2 data fallback
- [x] `app/src/main/java/com/intellias/watchdemo/DemoMetrics.kt` -- new. `object DemoMetrics { const val STEPS; const val HEART_RATE_BPM }`, the one place for demo values. -- REQ-18
- [x] `app/src/main/java/com/intellias/watchdemo/WatchDemoApp.kt` -- `WatchDemoApp(store)`: initial state is `store.load()`, kept only when its key matches a `faces` entry. A tap calls `store.save` and then sets state. `ResultScreen(face, onChange)`: `ScreenScaffold(scrollState)` + `TransformingLazyColumn(contentPadding)` with items: saved answer (emoji + description), confirmation text, "Change" `Button`, a metrics `ListHeader`, a steps row and a heart-rate row. Items use `transformedHeight` and `SurfaceTransformation` as in the docs sample. Text widths are not fixed. -- REQ-14 to REQ-20
- [x] `app/src/main/java/com/intellias/watchdemo/MainActivity.kt` -- `setContent { WatchDemoApp(AnswerStore(applicationContext)) }`
- [x] `app/src/main/res/values/strings.xml` -- `saved_answer` ("%1$s %2$s": emoji, description), `change` "Change", `metrics_title` "Today", `metric_steps_label` "Steps", `metric_steps_value` "%1$,d", `metric_heart_rate_label` "Heart rate", `metric_heart_rate_value` "%1$d bpm"
- [x] `app/build.gradle.kts` -- versionCode 2, versionName "0.2.0"
- [x] `docs/screenshots/story-2-reopen.png`, `story-2-after-reboot.png`, `story-2-change.png`, `story-2-metrics.png`, `story-2-corrupt-fallback.png` -- emulator captures, embedded in the PR body

**Acceptance Criteria:**
- REQ-11: `./gradlew assembleDebug` shall end with BUILD SUCCESSFUL and produce `app/build/outputs/apk/debug/app-debug.apk` with versionCode 2.
- INV-2, INV-3: The merged debug manifest shall contain 0 `<uses-permission>`.
- INV-11: `am start -W` cold-start TotalTime shall be recorded in the PR as emulator-indicative.
- INV-9, INV-10: The result-screen screenshots shall show nothing clipped by the round edge, and the code shall contain no `px` sizes.
- INV-14: The PR title, body, commits and files shall contain no names, client, engagement context, IPs, serials or pairing codes. The PR body shall contain `Closes #3`.
- Status in the PR shall read "built, run on emulator" and never claim the app works on the watch.

## Implementation Notes

- APIs checked in the 1.7.2 jars with `javap` before use: `TransformingLazyColumn`, `rememberTransformingLazyColumnState` (foundation.lazy); `ScreenScaffold(TransformingLazyColumnState, …)`, `ListHeader`, `Button(onClick, …, label, …)`, `SurfaceTransformation`, `rememberTransformationSpec`, `transformedHeight`, `TransformationSpec.applyContentTransformation` (material3). The non-clickable card is the `Card(modifier, …, transformation, content)` overload in `NonClickableCard.kt` (there is no `NonClickableCard` composable). `PaddingDefaults` is internal in 1.7.2 and cannot be used.
- Demo values: 7,384 steps and 72 bpm in `DemoMetrics.kt`.
- Build: `./gradlew assembleDebug` BUILD SUCCESSFUL with no compiler warnings; `aapt2 dump badging`: versionCode 2, versionName 0.2.0. Merged debug manifest: 0 `uses-permission`. No `px` in `app/src/main`.
- Emulator (Wear OS 6, API 36, 454x454, density 320): fresh install shows the question; cold start `am start -W` TotalTime 431 to 522 ms over seven launches (emulator-indicative only).
- Matrix results: tap writes `answer` and `answer_date` (`2026-12-11`); force-stop and relaunch shows the answer with Change; after `adb reboot` (uptime 0 min) the same; Change shows the question while prefs keep the old answer; a new tap overwrites the key; touch swipe and `adb shell input rotaryencoder scroll --axis SCROLL,±3` both move the list (screenshots differ before and after; rotary up returns to the top, rotary down to the end). Fallback to the question with the process alive for: garbage file (Android logs `XmlPullParserException` and loads an empty map), `<int name="answer">`, unknown key `great`, date `yesterday`, missing date. A valid answer dated the day before is still shown (owner decision 2).
- INV-9: nothing clipped at font scale 1.0 and 1.24 (Wear maximum), at the top of the list and at its end; font scale restored to 1.0.
- Review patch (2026-12-11): `minimumVerticalContentPadding` added to the first header (top only), the Change button and both metric cards, as in the docs Lists sample. Rebuilt and re-verified on the emulator by the build lead: versionCode 2, 0 `uses-permission`; fresh install shows the question; tap writes `good`/`2026-12-11`; force-stop and relaunch shows the answer with Change (cold TotalTime 433 to 483 ms); Change shows the question; re-answer overwrites to `bad`; garbage file and `<int name="answer">` both show the question with the process alive and no crash entries; `adb reboot` (uptime 15 s) then launch shows the saved answer; touch swipe and rotary reach the metrics, both cards inside the circle. Warm reopen after scrolling or after Change (Home, then launcher) recreates the activity on the emulator and shows the saved answer at the top.

## Plan Change Log

- 2026-12-11 — First emulator run showed the confirmation text clipped by the round edge at the top of the list. Two layout adjustments, both within the plan's intent: (1) the saved answer is the list's first item as a `ListHeader` (with `transformedHeight` and `SurfaceTransformation`), which keeps it clear of the narrow top; (2) the confirmation text uses `fillMaxWidth(0.9f)`, a width relative to the list rather than a fixed size, plus `transformedHeight` and the content transformation through `graphicsLayer`, so it stays inside the circle while it scrolls. The owner may read "Text widths are not fixed" as excluding the 0.9 fraction too; this is the point to check in review.

## Review Triage Log

Pass 1 (lens: quick), 5 findings: high 0, medium 0, low 2, false 1, maybe-false 1, pre-existing 1.

| # | Finding | Verdict | Route | Evidence |
|---|---------|---------|-------|----------|
| 1 | Warm reopen after scrolling to metrics, or after Change, keeps the old list position or the question (REQ-14) | maybe-false | defer | Emulator (Wear OS 6, API 36): scroll to the end then Home, and Change then Home; relaunch from the launcher reports `LaunchState: WARM` (new activity) and shows the saved answer with Change at the top both times. Unverified on the Samsung watch; would be medium if true. Ticket note added on story 3 (reopen check, REQ-24). |
| 2 | `commit()` result ignored in `AnswerStore.save` | low | reject | A failed commit needs a disk error on a demo watch; the fix adds a branch and an error state, not a direct correction. |
| 3 | Metrics screenshot mid-scroll; last card cut by the round edge (INV-9) | low | patch | Confirmed at the list end on the emulator: the heart-rate card's lower edge is cut flat. Items lack the docs' `minimumVerticalContentPadding`; patch adds it and retakes the screenshots. The plan already said "as in the docs sample", so a re-derivation would add nothing. |
| 4 | Confirmation width 0.9f vs "Text widths are not fixed" | false | reject | A fraction of the list width is relative, as story 1's 0.8f was; INV-10 forbids pixel sizes only. Accepted by the build lead. |
| 5 | Commit author metadata carries a personal name (INV-14) | pre-existing | defer | Every commit since the first has the same author; not caused by this change; raised with the owner. |

## Design Notes

- One screen instead of a pager or navigation: the brief allows "scrolls or swipes", and a list gives touch and rotary scrolling for free. Two states (null answer or answer) remain a single `if`.
- Corrupt prefs: on a malformed file, Android's `SharedPreferencesImpl` logs the error and loads an empty map, so `load()` returns null. Wrong types throw on `getString` and are caught. The next answer overwrites the file.
- `commit()` instead of `apply()`: the write is a few bytes, and it must be on disk before an immediate force-stop or reboot.
- No unit tests: the project has no test dependency, and adding one breaks "no new dependency". The matrix is checked on the emulator below.
- Metrics rows: label and value inside a non-clickable Wear M3 card, so that nothing on screen 2 looks tappable. The implementer verifies the 1.7.2 composable name in the jar before use.

## Verification

**Commands:**
- `java -version && adb version && echo $JAVA_HOME $ANDROID_HOME` -- expected: JDK 25, adb 1.0.41, SDK path. Already passed at planning.
- `$ANDROID_HOME/emulator/emulator -avd Wear_OS_Large_Round &` and then `adb -s emulator-5554 shell getprop ro.build.version.sdk` -- expected: 36
- `./gradlew assembleDebug` -- expected: BUILD SUCCESSFUL
- `grep -c uses-permission app/build/intermediates/merged_manifests/debug/*/AndroidManifest.xml` -- expected: 0
- `adb install -r app/build/outputs/apk/debug/app-debug.apk`, then `adb shell am start -W -n com.intellias.watchdemo/.MainActivity` -- expected: Success, TotalTime
- Tap a face, `adb shell am force-stop com.intellias.watchdemo`, launch -- expected: answer with Change (`story-2-reopen.png`)
- `adb reboot`, wait for `sys.boot_completed` = 1, launch -- expected: the same (`story-2-after-reboot.png`)
- `adb shell input swipe` upward, then rotary input (`adb shell input rotaryencoder scroll …`; check the syntax with `adb shell input`, or use the emulator's extended controls) -- expected: the list moves in each case, compared with a screenshot taken before it (`story-2-metrics.png`)
- Tap Change -- expected: question (`story-2-change.png`). Tap another face, then `adb shell run-as com.intellias.watchdemo cat shared_prefs/watch_demo.xml` -- expected: new key and today's date
- `adb shell run-as com.intellias.watchdemo sh -c 'printf garbage > shared_prefs/watch_demo.xml'`, force-stop, launch -- expected: question (`story-2-corrupt-fallback.png`). Repeat with `<int name="answer" value="3"/>` in a valid map -- expected: question
