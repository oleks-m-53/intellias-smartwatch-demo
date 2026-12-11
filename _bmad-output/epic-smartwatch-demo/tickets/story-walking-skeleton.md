---
id: 1
type: story
title: "Walking skeleton"
parent: epic-smartwatch-demo
covers: [REQ-01, REQ-02, REQ-03, REQ-04, REQ-05, REQ-06, REQ-07, REQ-08, REQ-09, REQ-10, REQ-11]
okrs: []
invariants: [INV-1, INV-2, INV-3, INV-4, INV-5, INV-6, INV-7, INV-8, INV-9, INV-10, INV-11, INV-12, INV-13, INV-14]
context: [docs/brief.md]
after: []
refined: true
hitl: true
risk: medium
tracker_id: "2"
remote: "https://github.com/oleks-m-53/intellias-smartwatch-demo/issues/2"
tracker_status: in-progress
assignee: "oleks-m-53"
---

# Walking skeleton

## Description

The project builds on the owner's Mac into an installable debug APK whose launcher icon opens the question screen, and a tap on a face shows the confirmation; story 2 builds on these screens. The owner fixes any missing java, adb or SDK setting the environment check reports.

## Requirements

- **REQ-01 — Environment check:** WHEN the first build starts, the build prompt shall check `java`, `adb` and the Android SDK path at `~/Library/Android/sdk`.
- **REQ-02 — Environment stop:** IF `java`, `adb` or the SDK path is missing, THEN the build prompt shall stop and give the exact fix commands with their expected output.
- **REQ-03 — Emulator image:** The emulator device "Wear OS Large Round" shall run the Wear OS 6.0 (API 36) system image instead of API 37.2.
- **REQ-04 — SDK levels:** The project shall build with compileSdk 36, targetSdk 36 and minSdk 34.
- **REQ-05 — Application id:** The app shall use the provisional application id `com.intellias.watchdemo`.
- **REQ-06 — Standalone manifest:** The manifest shall declare the watch hardware feature and the standalone meta-data.
- **REQ-07 — Launcher:** The watch app list shall show the app's launcher icon with the label "Intellias Demo".
- **REQ-08 — Question screen:** WHEN the app opens with no saved answer, the app shall show "How do you feel today?" with three faces: good, okay, bad.
- **REQ-09 — Tap targets:** Each face shall have a tap target of at least 48 dp.
- **REQ-10 — Confirmation:** WHEN the presenter taps a face, the app shall show the confirmation "Thanks. Drink more water today."
- **REQ-11 — Debug APK:** `./gradlew assembleDebug` shall produce an installable debug-signed APK.

## Invariants & Boundaries

- Binding invariants: `INV-1` (standalone), `INV-2` (offline), `INV-3` (no permissions), `INV-4` (no services), `INV-5` (stack), `INV-6` (versions verified), `INV-7` (editable texts), `INV-8` (editable colours), `INV-9` (round display), `INV-10` (no pixel sizes), `INV-11` (launch time), `INV-12` (watch builds), `INV-13` (version code), `INV-14` (public repository).
- Must not add: answer storage, the "Change" action or the metrics screen; story 2 owns them.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| REQ-01 | `java -version`, `adb version`, `which emulator`, `echo $JAVA_HOME $ANDROID_HOME`, `ls ~/Library/Android/sdk` | Each prints a version, a path or the SDK folders; `JAVA_HOME` points to Android Studio's bundled JDK | Shell, output in the pull request |
| REQ-02 | One of the three is missing | The prompt stops and prints the exact commands to fix it | Read the prompt's stop message |
| REQ-03 | `emulator -list-avds`, then the device details in Device Manager | "Wear OS Large Round" boots with the Wear OS 6.0 API 36 image | Emulator boot screen or `adb shell getprop ro.build.version.sdk` prints 36 |
| REQ-04, REQ-05, REQ-06 | Project build files and manifest | compileSdk 36, targetSdk 36, minSdk 34; `com.intellias.watchdemo`; watch feature and standalone meta-data present | Review in the pull request |
| REQ-07 | Open the emulator app list | Icon with label "Intellias Demo" | Screenshot |
| REQ-08, REQ-09 | Tap the app icon | Question text and three faces, each at least 48 dp, nothing clipped | Screenshot |
| REQ-10 | Tap any face | "Thanks. Drink more water today." | Screenshot |
| REQ-11 | `./gradlew assembleDebug` | BUILD SUCCESSFUL and a debug APK in `app/build/outputs/apk/debug/` | Shell, output in the pull request |
| INV-2, INV-3 | Merged manifest of the debug build | No `<uses-permission>` entries, INTERNET included | `app/build/intermediates/merged_manifests/debug/` review |
| INV-7, INV-8 | Code review | Every visible text in `strings.xml`; every colour from one definition | Review in the pull request |
| INV-9, INV-10 | Screenshots on the Large Round emulator; layout code | Nothing clipped by the round edge; no `px` sizes | Screenshot and review |
| INV-11 | `adb shell am start -W` on the launcher activity (emulator, indicative) | `TotalTime` reported in the pull request | Shell |
| INV-13, INV-14 | `versionCode`; pull request title, body and commits | versionCode higher than the last delivered build; no names, IPs, serials or pairing codes | Review in the pull request |

Verify: On the Wear OS 6 (API 36) emulator, tap the app icon, tap a face, and see the confirmation text; the pull request carries a screenshot of each screen.

## References

- parent — _bmad-output/epic-smartwatch-demo/epic-smartwatch-demo.md, section Requirements
- brief — docs/brief.md, sections Target, Demo scenario, Functional requirements, Development environment, Verification and wording, Deadlines (first installable debug build: 11 December 2026)

## Notes

- Decision: 2026-12-11 — The owner is new to Android development: every command comes with the output to expect.
- Decision: 2026-12-11 — The owner's Mac runs Android Studio 2026.2.3 with SDK Platform 36, the Wear OS 6.0 ARM 64 v8a image, platform-tools and the emulator installed (brief, Development environment).
