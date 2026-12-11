---
tracker_id: "1"
remote: "https://github.com/oleks-m-53/intellias-smartwatch-demo/issues/1"
type: epic
title: "Smartwatch demo"
okrs: [OKR-1]
invariants: [INV-1, INV-2, INV-3, INV-4, INV-5, INV-6, INV-7, INV-8, INV-9, INV-10, INV-11, INV-12, INV-13, INV-14]
sources: [docs/brief.md]
companions: []
after: []
status: in-progress
refined: true
risk: high
---

# Smartwatch demo

## Description

A small standalone Wear OS app that the presenter opens on a Samsung Galaxy Watch7 during a client demo and completes in 10 to 15 seconds, to show that the company builds for wearable devices. It must work every time with nothing to debug on site. Timeline: first installable debug build on 11 December 2026, final build on 16 December 2026, demo on 18 December 2026; after 12 December the presenter installs updates from a Windows laptop. Source: `docs/brief.md` in this repository.

## Outcome

The presenter completes the demo scenario on the watch in 10 to 15 seconds, offline, with no crash, blank screen or permission dialog.

## OKRs

| ID | Measure | Baseline | Passable | Good | Excellent | How Measured | Owning Stories |
| --- | --- | --- | --- | --- | --- | --- | --- |
| OKR-1 | Demo scenario steps 1 to 6 completed on the watch in one run | No app | 10 to 15 seconds, no crash, blank screen or permission dialog | — | — | Rehearsal by the presenter on the watch in airplane mode | S3 |

## Invariants

- **INV-1 — Standalone (C1):** The app shall work with no phone companion app and no pairing-dependent feature.
- **INV-2 — Offline (C2):** The app shall work identically in airplane mode, with no INTERNET permission declared.
- **INV-3 — No permissions (C3):** The app shall run with no runtime permission and no real sensor data.
- **INV-4 — No services (C4):** The app shall include no backend, account, analytics, crash reporting or Google Play services dependency.
- **INV-5 — Stack (C5):** The app shall be one Kotlin module with one activity, built with Compose for Wear OS at current stable versions.
- **INV-6 — Versions verified (C5):** The builder shall verify every library version and API against the official Android documentation.
- **INV-7 — Editable texts (F6):** Every user-visible text shall live in English string resources.
- **INV-8 — Editable colours (F6):** Every colour the app shows shall come from one definition in the code.
- **INV-9 — Round display (Q3):** Every screen shall show its full content on a large round display with nothing clipped by the round edge.
- **INV-10 — No pixel sizes (Target):** The layout shall use no hard-coded pixel sizes.
- **INV-11 — Launch time (Q1):** The app shall show its first screen within 2 seconds of the icon tap on the target device.
- **INV-12 — Watch builds (C7, C8):** Every APK for the watch shall be debug-signed on the owner's Mac with its local debug keystore, never by CI.
- **INV-13 — Version code (C8):** Every delivered build shall carry a higher versionCode than the build before it.
- **INV-14 — Public repository (brief rules):** No file, commit, issue or pull request text shall contain person names, client names, engagement context, transcripts, device identifiers, IP addresses, pairing codes or logos.

## Requirements

- **REQ-01 — Environment check:** WHEN the first build starts, the build prompt shall check `java`, `adb` and the Android SDK path at `~/Library/Android/sdk`.
- **REQ-02 — Environment stop:** IF `java`, `adb` or the SDK path is missing, THEN the build prompt shall stop and give the exact fix commands with their expected output.
- **REQ-03 — Emulator image:** The emulator device "Wear OS Large Round" shall run the Wear OS 6.0 (API 36) system image instead of API 37.2.
- **REQ-04 — SDK levels:** The project shall build with compileSdk 36, targetSdk 36 and minSdk 34.
- **REQ-05 — Application id:** The app shall use the provisional application id `com.intellias.watchdemo`.
- **REQ-06 — Standalone manifest (C1):** The manifest shall declare the watch hardware feature and the standalone meta-data.
- **REQ-07 — Launcher (F1):** The watch app list shall show the app's launcher icon with the label "Intellias Demo".
- **REQ-08 — Question screen (F2):** WHEN the app opens with no saved answer, the app shall show "How do you feel today?" with three faces: good, okay, bad.
- **REQ-09 — Tap targets (F2):** Each face shall have a tap target of at least 48 dp.
- **REQ-10 — Confirmation (F4):** WHEN the presenter taps a face, the app shall show the confirmation "Thanks. Drink more water today."
- **REQ-11 — Debug APK (C7):** `./gradlew assembleDebug` shall produce an installable debug-signed APK.
- **REQ-12 — Store answer (F3):** WHEN the presenter taps a face, the app shall store the answer and its date on the watch.
- **REQ-13 — Survive restart (F3):** The stored answer shall survive an app restart and a watch reboot.
- **REQ-14 — Reopen (scenario):** WHEN the app opens with a saved answer, the app shall show the saved answer with the confirmation.
- **REQ-15 — Change action (scenario):** WHILE the app shows a saved answer, the app shall offer a "Change" action.
- **REQ-16 — Change returns (scenario):** WHEN the presenter taps "Change", the app shall show the question screen.
- **REQ-17 — Metrics screen (F5):** WHEN the presenter scrolls or swipes from the confirmation, the app shall show today's steps and last heart rate.
- **REQ-18 — Demo values (F5):** The metrics screen shall show fixed demo values defined in one place in the code.
- **REQ-19 — Touch scroll (F5):** The metrics screen shall scroll by touch.
- **REQ-20 — Bezel scroll (F5):** The metrics screen shall scroll by rotating bezel or crown input.
- **REQ-21 — Brand (C9):** The app shall use one brand colour constant and the placeholder text "Intellias".
- **REQ-22 — Provisional identity (C10):** The application id and the app label shall each be defined in exactly one place.
- **REQ-23 — Screen on (C6):** WHILE the app is in the foreground, the app shall keep the screen on.
- **REQ-24 — Reopen safe (Q2):** WHEN the presenter reopens the app, the app shall show a complete screen without a crash.
- **REQ-25 — Ambient safe (Q2):** WHEN the watch returns from ambient mode, the app shall show a complete screen without a crash.
- **REQ-26 — Data fallback (Q2):** IF the stored data is missing or unreadable, THEN the app shall show the question screen.
- **REQ-27 — Install instructions (Deliverables):** The repository shall hold install instructions in Ukrainian for a non-developer on Windows.
- **REQ-28 — Install coverage (Deliverables):** The install instructions shall cover developer mode, wireless debugging, adb pair, adb connect, adb install, launch and failed steps.
- **REQ-29 — Demo script (Deliverables):** The repository shall hold a one-page demo script covering what to tap, a sleeping watch and a missing app icon.
- **REQ-30 (OKR-1) — Rehearsal record:** WHEN the presenter rehearses the scenario on the watch, the owner shall record its duration and any failure.

## Story Coverage Matrix

| Story | Chunky Vertical Slice | Requirements Covered | Binding Invariants | OKRs Moved |
| --- | --- | --- | --- | --- |
| **S1** | Walking skeleton: environment, project, launcher icon, question screen, tap to confirmation, installable debug APK | REQ-01 to REQ-11 | INV-1 to INV-14 | — |
| **S2** | Persistence and metrics: stored answer, reopen with "Change", metrics screen with demo values and bezel scrolling | REQ-12 to REQ-20 | INV-1 to INV-14 | — |
| **S3** | Finish: brand and provisional identity, keep-screen-on, Q2 fallbacks, install instructions, demo script | REQ-21 to REQ-30 | INV-1 to INV-14 | OKR-1 |

## Done when

- Every story passes `./gradlew assembleDebug` and runs on the Wear OS 6 (API 36) emulator, with a screenshot of each screen in its pull request.
- The final debug APK from the owner's Mac is installed on the watch over Wi-Fi adb (INV-12, INV-13).
- The presenter completes the demo scenario on the watch in airplane mode in 10 to 15 seconds with no permission dialog (OKR-1, INV-2, INV-3).
- The Ukrainian install instructions and the one-page demo script are in the repository (REQ-27 to REQ-29); the rehearsal record shows OKR-1 met (REQ-30).
- No pushed file, commit, issue or pull request breaks the public repository rules (INV-14).

## Boundaries

- Non-goal: Apple Watch, phone app, real sensor data, store publication, backend, user accounts, localisation, analytics, tiles, complications, watch faces, notifications.
- Non-goal: release signing and CI-built APKs for the watch.
- Non-goal: logo files; approved brand assets come later.

## References

- brief — docs/brief.md, sections Target, Demo scenario, Functional requirements, Constraints, Quality requirements, Development environment, Verification and wording, Public repository rules, Deliverables, Plan

## Notes

- Assumption: Scenario, texts, app name, application id and colours are built as written while approval is pending.
- Open question: Wireless adb pairing with this watch, Samsung Auto Blocker during adb install, and adb on the presenter's work laptop are unverified on the real device; story 3 owns the answer.
- Decision: 2026-12-11 — The owner fixed the split to the brief's three stories: no further stories, architecture documents or research spikes.
- Decision: 2026-12-11 — PRD, UX and architecture companions skipped by the owner; the brief settles scope and its Demo scenario is the screen flow.
- Decision: 2026-12-11 — Launch time (Q1) and round layout (Q3) are invariants on every story, because the Plan assigns them to no single story.
- Decision: 2026-12-11 — Build order 1 → 2 → 3: each story extends the screens and code of the one before it.
- Decision: 2026-12-11 — Pull requests stay small; each one is reviewed in a separate window before merge (brief, Verification and wording).
- Assumption: Q1's "about two seconds" is checked as 2 seconds from icon tap to question screen on the watch; the owner may relax it.
- Assumption: Demo step 6 (side button returns to the watch face) is Wear OS system behaviour; story 3's rehearsal checks it and no app requirement exists.
- Check beyond criteria (high risk): a full rehearsal on the watch in airplane mode after the last installed build, not only on the emulator.
- Decision: 2026-12-11 — Status is reported by stage: built, run on emulator, installed on the watch, rehearsed by the presenter. Passing a build or the emulator is not "works on the watch".
