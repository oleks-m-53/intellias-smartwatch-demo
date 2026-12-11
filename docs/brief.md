# Brief: Intellias smartwatch demo

A very small standalone Wear OS app that the presenter opens on their own watch in front of a client and completes in 10 to 15 seconds, to show that the company builds for wearable devices. It must work every time with nothing to debug on site.

## Target

- Platform: Wear OS 6 (Android 16, API level 36), Samsung One UI 8 Watch.
- Device: Samsung Galaxy Watch7, SM-L310 (round display, Bluetooth model). One physical device, owned by the presenter. Display resolution not confirmed: never hard-code pixel sizes.
- SDK levels: compileSdk 37, targetSdk 36, minSdk 34. compileSdk was raised from 36 on 2026-12-11 because the current stable Wear Compose (1.7.2) requires it; targetSdk and minSdk are unchanged, so runtime behaviour is that of an API 36 app.
- Application id `com.intellias.watchdemo`, app label "Intellias Demo". Both provisional until approval.

## Deadlines

- First installable debug build: Friday 11 December 2026 (install call with the presenter before travelling on Saturday 12 December).
- Final build: Wednesday 16 December 2026.
- Demo: Friday 18 December 2026.
- After 12 December the presenter installs updates herself from a Windows laptop.

## Demo scenario

Sent for approval; approval is pending, build on it as written.

1. The presenter opens the app list on the watch and taps the app icon.
2. Screen 1 asks "How do you feel today?" with three faces: good, okay, bad.
3. The presenter taps one face.
4. The answer is saved on the watch and a confirmation appears: "Thanks. Drink more water today."
5. The presenter scrolls or swipes to screen 2: today's steps and last heart rate.
6. The presenter presses the side button to return to the watch face.

Opening the app again shows the saved answer with the confirmation and a "Change" action that returns to the question, so the demo can be rehearsed and repeated.

## Functional requirements

- F1. Launcher icon and app label visible in the watch app list.
- F2. Question screen with three tappable faces, each at least 48 dp, usable on a round display.
- F3. The selected answer and its date are stored locally and survive app restart and watch reboot.
- F4. Confirmation screen with the recommendation text.
- F5. Metrics screen with steps and heart rate from fixed demo values defined in one place in the code. Scrolling works by touch and by the rotating bezel or crown input.
- F6. All user-visible texts in string resources, English only. Texts and colours may change after approval, so keep them trivially editable.

## Constraints

- C1. Standalone Wear OS app: no phone companion app, no pairing-dependent features. Declare the watch hardware feature and the standalone meta-data in the manifest.
- C2. No network use and no INTERNET permission. The app must behave identically in airplane mode.
- C3. No runtime permissions of any kind in this version. No real sensor data: no Health Services, no step or heart-rate permission. A permission dialog during the demo is a failure.
- C4. No backend, no accounts, no analytics, no crash reporting, no Google Play services dependency.
- C5. Kotlin and Compose for Wear OS, single module, single activity, current stable library versions. Verify versions and APIs against the official Android documentation, not from memory.
- C6. Keep the screen on while the app is in the foreground, so the watch does not dim in the middle of the demo.
- C7. Distribution is a debug-signed APK installed with adb over Wi-Fi. No app store, no release signing.
- C8. Every build that goes onto the watch is built on the owner's Mac with its local debug keystore. An APK signed with a different key cannot update the installed app without uninstalling it, so CI-built APKs are never used for the watch. Increase versionCode with every delivered build.
- C9. Branding: a brand colour constant and the text "Intellias" as a placeholder. Do not commit logo files; approved assets come later.
- C10. Application id and label as in Target, provisional until approval.

## Quality requirements

- Q1. From tapping the icon to the question screen in about two seconds on the target device.
- Q2. No crash or blank screen when the app is reopened, when the watch returns from ambient mode, or when stored data is missing or unreadable (fall back to the question screen).
- Q3. Layout correct on a large round display: nothing clipped by the round edge.

## Development environment (owner's Mac, Apple Silicon)

- Android Studio 2026.2.3 with its bundled JDK. SDK at `~/Library/Android/sdk`.
- Installed: Android SDK Platform 36, Wear OS 6.0 ARM 64 v8a system image, platform-tools, emulator.
- Emulator device "Wear OS Large Round" exists but was created on API 37.2; it must be switched to the Wear OS 6.0 (API 36.0) image before use.
- `ANDROID_HOME`, `JAVA_HOME` and `PATH` may not be set in the shell yet. The first build prompt must check `java`, `adb` and the SDK path and stop with exact instructions if something is missing.
- The owner is new to Android development: give exact commands and say what output to expect.

## Verification and wording

- Each story is verified by `./gradlew assembleDebug` and by running on the Wear OS 6 (API 36) emulator, with a screenshot of each screen attached to the pull request.
- Report status precisely: built, run on emulator, installed on the watch, rehearsed by the presenter. Passing a build or the emulator is not "works on the watch".
- Pull requests stay small. Each one is also reviewed in a separate window before merge.

## Public repository rules

This repository is public on purpose as a showcase of the kit. It may contain the app source, this brief, the stories and the timeline. It must not contain the client's name, any person's name, the meeting or engagement context, call transcripts, device serial numbers, IP addresses or pairing codes, or Intellias logo files. Refer to "a client demo" and "the presenter". The rule covers the client side; the repository owner's own name in commit metadata is public on GitHub anyway and is not covered. Every file, commit message, issue and pull request text is checked against this before it is pushed.

## Assumptions and unknowns

- Scenario, texts, app name and colours are not yet approved by the requester.
- Not verified on the real device: wireless adb pairing with this watch, whether Samsung's Auto Blocker interferes with adb install, and whether the presenter's work laptop allows adb to run.

## Out of scope

Apple Watch, phone app, real sensor data, store publication, backend, user accounts, localisation, analytics, tiles, complications, watch faces, notifications.

## Deliverables

- Debug APK built on the owner's Mac.
- Install instructions for the presenter: a non-developer on Windows, in Ukrainian, covering enabling developer mode, wireless debugging, adb pair, adb connect, adb install, launch, and what to do when a step fails.
- A one-page demo script: what to tap and what to do if the watch sleeps or the app is not where expected.

## Plan: one epic, three stories

No further stories, architecture documents or research spikes.

1. Walking skeleton: project setup, launcher icon, question screen with three faces, tap leads to the confirmation screen. Result: an installable debug APK.
2. Persistence and metrics: store the answer, reopen behaviour with "Change", metrics screen with demo values and bezel scrolling.
3. Finish: brand colours and label, keep-screen-on, the fallback cases in Q2, install instructions and demo script.
