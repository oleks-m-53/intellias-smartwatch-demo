---
title: 'Walking skeleton: Wear OS project, question and confirmation screens'
type: feature
ticket: '1'
created: '2026-12-11'
status: built
baseline_revision: '7eb81b3748e6c9d3dad33dfd88696fe2664a4634'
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

**Traces:** REQ-01, REQ-02, REQ-03, REQ-04, REQ-05, REQ-06, REQ-07, REQ-08, REQ-09, REQ-10, REQ-11; INV-1 to INV-14

**Problem:** The repository holds no app. The owner needs an installable debug APK today that opens a question screen and shows a confirmation after a tap, as the base for stories 2 and 3.

**Approach:** One Gradle module `app` with one `ComponentActivity` hosting Compose for Wear OS Material 3. Screen state is a single in-memory value: no answer shows the question, a tapped answer shows the confirmation.

## Boundaries & Constraints

**Always:** INV-1, INV-2, INV-3, INV-4, INV-5, INV-6, INV-7, INV-8, INV-9, INV-10, INV-11, INV-12, INV-13, INV-14. Manifest declares `android.hardware.type.watch` and meta-data `com.google.android.wearable.standalone` = `true`. No `<uses-permission>` in the merged manifest. All visible text, emoji and content descriptions in `res/values/strings.xml`; all colours in `res/values/colors.xml`. Sizes in dp/sp only. versionCode 1, versionName "0.1.0". Every version pinned in `gradle/libs.versions.toml` and checked against official sources.

**Decision (2026-12-11, owner): compileSdk 37, targetSdk 36, minSdk 34, Wear Compose 1.7.2.** Reason: current stable Wear Compose 1.7.2 declares minCompileSdk 37; targetSdk 36 keeps API 36 runtime behaviour. The PR body records this as a departure from REQ-04 / the brief's compileSdk 36.

**Never:** answer storage, "Change" action, metrics screen (story 2); brand colour, keep-screen-on, Q2 fallbacks (story 3); navigation library, Compose BOM, Horologist, Play services, network, analytics, ui-tooling; logo files; release signing; committing `local.properties` or build output.

## I/O & Edge-Case Matrix

| ID | Scenario | Input / State | Expected Output / Behavior | Error Handling |
|----|----------|--------------|---------------------------|----------------|
| REQ-08 | First open | Tap launcher icon | "How do you feel today?" and three faces (good, okay, bad), nothing clipped | No error expected |
| REQ-09 | Tap target | Any face | Tap target ≥ 48 dp | No error expected |
| REQ-10 | Answer | Tap any face | "Thanks. Drink more water today." | No error expected |
| INV-9 | Rotation of state | Activity recreated on confirmation | Confirmation stays (state survives via `rememberSaveable`) | No crash |

</frozen-after-approval>

## Code Map

Greenfield: the repository holds only `docs/`, `_bmad*`, `README.md`, `skills-lock.json`, `.gitignore` (BMAD entries; keep them).

Verified on 2026-12-11 (Google Maven metadata, developer.android.com, gradle.org):
- Gradle 9.9.4 (latest stable, runs on JDK 17–27; owner's JDK is Android Studio's JDK 25).
- AGP 9.5.3 (latest stable; needs Gradle ≥ 9.6.0, supports API up to 37). Built-in Kotlin: do not apply `org.jetbrains.kotlin.android`.
- Kotlin Compose compiler plugin `org.jetbrains.kotlin.plugin.compose` 2.5.0 (latest stable Kotlin); AGP aligns its built-in Kotlin to it.
- `androidx.activity:activity-compose` 1.13.0 (latest stable; minCompileSdk 36).
- `androidx.wear.compose:compose-material3` and `compose-foundation` 1.7.2 (latest stable; minCompileSdk 37, AGP ≥ 9.1).
- SDK Platform 37 present at `~/Library/Android/sdk/platforms/android-37.0` (API 37.0, rev 2); `sdkmanager` is not installed.
- Emulator: AVD "Wear OS Large Round" now uses `system-images/android-36/android-wear-signed/arm64-v8a`; boots with SDK 36, 454×454, density 320 (~227 dp wide).

## Tasks & Acceptance

**Execution:**
- [x] `gradlew`, `gradlew.bat`, `gradle/wrapper/*` -- generate with the official Gradle 9.9.4 distribution (`gradle wrapper --gradle-version 9.9.4 --gradle-distribution-sha256-sum <sum from gradle.org>`) -- committed wrapper with checksum
- [x] `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml` -- root project `intellias-smartwatch-demo`, `include(":app")`, google() and mavenCentral() only, plugins via catalog aliases
- [x] `.gitignore` -- append Android entries: `.gradle/`, `build/`, `local.properties`, `.idea/`, `*.iml`, `.kotlin/`, `captures/`, `.DS_Store`
- [x] `app/build.gradle.kts` -- `com.android.application` + compose compiler plugin; namespace and applicationId `com.intellias.watchdemo`; compileSdk 37, targetSdk 36, minSdk 34; versionCode 1; Java 17 target; debug build only
- [x] `app/src/main/AndroidManifest.xml` -- watch feature, standalone meta-data, `@string/app_name` label, `@mipmap/ic_launcher` icon, one exported launcher `MainActivity`, theme `@android:style/Theme.DeviceDefault`
- [x] `app/src/main/res/values/strings.xml`, `colors.xml` -- app name, question, three emoji faces and their content descriptions, confirmation; icon colours
- [x] `app/src/main/res/mipmap-anydpi/ic_launcher.xml`, `drawable/ic_launcher_foreground.xml` -- adaptive icon: solid colour background, simple vector smiling face (no logo)
- [x] `app/src/main/java/com/intellias/watchdemo/MainActivity.kt` -- `setContent { WatchDemoApp() }`
- [x] `app/src/main/java/com/intellias/watchdemo/WatchDemoApp.kt` -- `MaterialTheme` + `AppScaffold` + `ScreenScaffold`; `QuestionScreen(onAnswer)` and `ConfirmationScreen()`; state `rememberSaveable { mutableStateOf<String?>(null) }`
- [x] `docs/screenshots/story-1-question.png`, `story-1-confirmation.png` -- emulator screenshots, embedded in the pull request body

**Acceptance Criteria:**
- REQ-04: The build files shall state compileSdk 37 (owner decision), targetSdk 36 and minSdk 34.
- REQ-05: The debug APK's package shall be `com.intellias.watchdemo`.
- REQ-06: The merged debug manifest shall contain `android.hardware.type.watch` and `com.google.android.wearable.standalone` = `true`.
- REQ-07: The emulator app list shall show the icon labelled "Intellias Demo".
- REQ-11: `./gradlew assembleDebug` shall end with BUILD SUCCESSFUL and produce `app/build/outputs/apk/debug/app-debug.apk`.
- INV-2, INV-3: The merged debug manifest shall contain no `<uses-permission>`.
- INV-11: `adb shell am start -W` shall report `TotalTime`, recorded in the PR as emulator-indicative.
- REQ-04: The PR body shall record compileSdk 37 and its reason as a departure from the brief.
- INV-14: No file, commit or PR text shall contain names, client, engagement context, IPs, serials or pairing codes.

## Implementation Notes

- Versions re-checked on 2026-12-11 against Google Maven metadata, Maven Central and services.gradle.org: AGP 9.5.3, Kotlin compose plugin 2.5.0, activity-compose 1.13.0, Wear Compose 1.7.2, Gradle 9.9.4. Distribution SHA-256 `b2e9488498a2495d12f499d55c9a16fc48b1961ef051d384e13276e333de9f9b` and wrapper JAR SHA-256 `621008afc4f5d59357fcf06ffa644dd5aade5e091bdc363742710445f73cdaf8` match gradle.org.
- Merged manifest: androidx.core injects a signature-level `${applicationId}.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (`<permission>` + `<uses-permission>`), used only on API < 33. With minSdk 34 it is dead, so `app/src/main/AndroidManifest.xml` removes both with `tools:node="remove"` to meet INV-2/INV-3 (0 `uses-permission`).
- Wear M3 `FilledTonalIconButton` defaults to 52 dp (`IconButtonDefaults.DefaultButtonSize`) and already applies `minimumInteractiveComponentSize()` internally (checked in the 1.7.2 sources), so the code adds no extra size modifier. Rendered tap targets: 104 px at density 320 = 52 dp.
- Release variant disabled through `androidComponents.beforeVariants` so the module builds debug only.
- `ScreenScaffold` overload without a scroll state is used, since neither screen scrolls in story 1.
- Emulator (Wear OS 6, API 36, 454x454, density 320): install Success; `am start -W` cold start TotalTime 601 ms (emulator-indicative only). INV-9 checked by changing the system font scale while on the confirmation screen: logcat shows the activity relaunch, and the confirmation remained; font scale restored to 1.0.
- The Wear OS 6 launcher grid shows no text labels; `story-1-app-list.png` was taken in the launcher's List view, which was switched back to Grid view afterwards.

## Plan Change Log

## Review Triage Log

Pass 1 (lens: quick), 6 findings: high 0, medium 0, low 2, false 3, maybe-false 0, rejected non-code 1.

| # | Finding | Verdict | Route | Evidence |
|---|---------|---------|-------|----------|
| 1 | compileSdk 37 against REQ-04's 36 in story and epic | false | reject | Owner decision of 2026-12-11 is in the frozen block; ticket files are never edited by a build; the PR body records the departure. |
| 2 | Matrix row and notes call state retention "INV-9" | false | reject | Plan-wording only, no code defect; round-edge clipping (INV-9) is evidenced by the screenshots and the font-scale check in row 3. |
| 3 | Emoji and question text may clip at larger font scales | false | reject | Emulator screenshots at font scale 1.24 (Wear maximum) and 1.5: all three faces and the question fit within the round edge, nothing clipped. |
| 4 | Screen colours come from the Wear M3 default scheme, not from the app's one definition (INV-8) | low | reject | Real but cosmetic for story 1; fix needs a new colour-scheme definition, not a direct correction. Story 3 adds the brand colour (REQ-21); ticket note added on story 3 so it defines the app colour scheme in one place. |
| 5 | `wear-compose-foundation` declared but unused | low | patch | No `androidx.wear.compose.foundation` import in the app; material3 brings it transitively. Delete the declaration and catalog entry. |
| 6 | REQ-01, REQ-03, REQ-04 note, INV-11, INV-14 live in the PR body | false | reject | Not a diff defect; the PR body carries them and is checked against INV-14 before opening. |

## Design Notes

- Faces are emoji text (🙂 😐 🙁) inside Wear M3 icon buttons sized to the library default (52 dp) with `minimumInteractiveComponentSize`; emoji live in `strings.xml`, so wording and faces stay editable without code changes. Verify exact composable names and default sizes against the Wear Compose reference before use.
- Question layout: centred column, question text limited to ~80 % width and centred, row of three buttons below. On a ~227 dp round screen the middle band fits three 52 dp buttons with spacing.
- No navigation library: two screens switched by one state value keeps story 1 minimal; story 2 decides navigation when it adds "Change" and metrics.
- Colours: screens use the default Wear M3 colour scheme; only icon colours exist, in `colors.xml`. Story 3 adds the brand colour.

## Verification

**Commands:**
- `java -version && adb version && echo $JAVA_HOME $ANDROID_HOME` -- expected: JDK 25 (Android Studio), adb 37.x, `~/Library/Android/sdk`; output goes in the PR body (REQ-01)
- `adb -s emulator-5554 shell getprop ro.build.version.sdk` -- expected: 36; output goes in the PR body (REQ-03)
- `./gradlew assembleDebug` -- expected: BUILD SUCCESSFUL, APK in `app/build/outputs/apk/debug/`
- `grep -c uses-permission app/build/intermediates/merged_manifests/debug/*/AndroidManifest.xml` -- expected: 0
- `adb -s emulator-5554 install -r app/build/outputs/apk/debug/app-debug.apk` -- expected: Success
- `adb -s emulator-5554 shell am start -W -n com.intellias.watchdemo/.MainActivity` -- expected: Status ok, TotalTime reported
- `adb -s emulator-5554 exec-out screencap -p > docs/screenshots/story-1-question.png`, tap a face (`adb shell input tap`), then the same for `story-1-confirmation.png` -- expected: both screens as in the matrix, nothing clipped
- Open the emulator app list and capture `docs/screenshots/story-1-app-list.png` -- expected: icon with label "Intellias Demo" (REQ-07)

