---
id: 3
type: story
title: "Finish"
parent: epic-smartwatch-demo
covers: [REQ-21, REQ-22, REQ-23, REQ-24, REQ-25, REQ-26, REQ-27, REQ-28, REQ-29, REQ-30]
okrs: [OKR-1]
invariants: [INV-1, INV-2, INV-3, INV-4, INV-5, INV-6, INV-7, INV-8, INV-9, INV-10, INV-11, INV-12, INV-13, INV-14]
context: [docs/brief.md]
after: [2]
refined: true
hitl: true
risk: high
tracker_id: "4"
remote: "https://github.com/oleks-m-53/intellias-smartwatch-demo/issues/4"
tracker_status: in-progress
assignee: "oleks-m-53"
---

# Finish

## Description

The app carries its brand colour and provisional identity, keeps the screen on, survives the reopen, ambient and bad-data cases of story 2's stored answer, and ships with Ukrainian install instructions and a demo script. The presenter installs and rehearses it on the watch.

## Requirements

- **REQ-21 — Brand:** The app shall use one brand colour constant and the placeholder text "Intellias".
- **REQ-22 — Provisional identity:** The application id and the app label shall each be defined in exactly one place.
- **REQ-23 — Screen on:** WHILE the app is in the foreground, the app shall keep the screen on.
- **REQ-24 — Reopen safe:** WHEN the presenter reopens the app, the app shall show a complete screen without a crash.
- **REQ-25 — Ambient safe:** WHEN the watch returns from ambient mode, the app shall show a complete screen without a crash.
- **REQ-26 — Data fallback:** IF the stored data is missing or unreadable, THEN the app shall show the question screen.
- **REQ-27 — Install instructions:** The repository shall hold install instructions in Ukrainian for a non-developer on Windows.
- **REQ-28 — Install coverage:** The install instructions shall cover developer mode, wireless debugging, adb pair, adb connect, adb install, launch and failed steps.
- **REQ-29 — Demo script:** The repository shall hold a one-page demo script covering what to tap, a sleeping watch and a missing app icon.
- **REQ-30 (OKR-1) — Rehearsal record:** WHEN the presenter rehearses the scenario on the watch, the owner shall record its duration and any failure.

## Invariants & Boundaries

- Binding invariants: `INV-1` (standalone), `INV-2` (offline), `INV-3` (no permissions), `INV-4` (no services), `INV-5` (stack), `INV-6` (versions verified), `INV-7` (editable texts), `INV-8` (editable colours), `INV-9` (round display), `INV-10` (no pixel sizes), `INV-11` (launch time), `INV-12` (watch builds), `INV-13` (version code), `INV-14` (public repository).
- Must not add: logo files (C9), device serial numbers, IP addresses or pairing codes in the instructions (INV-14); use placeholders such as `<watch-ip>:<port>`.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| REQ-21, REQ-22 | Code review | One brand colour constant, "Intellias" text; application id and label each set in one place | Review in the pull request |
| REQ-23 | Leave the app open past the emulator's screen timeout | The screen stays on | Emulator check |
| REQ-24 | Close and reopen the app several times | A complete screen each time, no crash | Emulator check |
| REQ-25 | Send the emulator to ambient mode and wake it | A complete screen, no blank screen or crash | Emulator check |
| REQ-26 | Clear or corrupt the stored data, then open the app | The question screen | `adb shell pm clear com.intellias.watchdemo`, then screenshot |
| REQ-27, REQ-28 | Read the Ukrainian instructions | Every listed step is present, each with what to do when it fails | Review in the pull request |
| REQ-29 | Read the demo script | One page with the taps, the sleeping watch case and the missing icon case | Review in the pull request |
| Scenario step 6 | Press the side button during the rehearsal | The watch face returns | Rehearsal check |
| REQ-30 (OKR-1) | The presenter rehearses on the watch in airplane mode | Duration of 10 to 15 seconds, no crash, blank screen or permission dialog | Recorded rehearsal result |
| INV-2, INV-3 | Merged manifest of the debug build | No `<uses-permission>` entries, INTERNET included | `app/build/intermediates/merged_manifests/debug/` review |
| INV-7, INV-8 | Code review | Every visible text in `strings.xml`; every colour from one definition | Review in the pull request |
| INV-9, INV-10 | Screenshots on the Large Round emulator; layout code | Nothing clipped by the round edge; no `px` sizes | Screenshot and review |
| INV-11 | `adb shell am start -W` on the launcher activity (emulator, indicative) | `TotalTime` reported in the pull request | Shell |
| INV-13, INV-14 | `versionCode`; pull request title, body and commits | versionCode higher than the last delivered build; no names, IPs, serials or pairing codes | Review in the pull request |

Verify: `./gradlew assembleDebug` passes, each screen runs on the Wear OS 6 (API 36) emulator with a screenshot in the pull request, and the presenter installs the final APK by following the Ukrainian instructions and completes the demo scenario in 10 to 15 seconds in airplane mode. Status is reported by stage: built, run on emulator, installed on the watch, rehearsed by the presenter.

## References

- parent — _bmad-output/epic-smartwatch-demo/epic-smartwatch-demo.md, section Requirements
- brief — docs/brief.md, sections Constraints, Quality requirements, Deliverables, Assumptions and unknowns, Verification and wording, Deadlines (final build: 16 December 2026; demo: 18 December 2026)

## Notes

- Open question: Wireless adb pairing with this watch, Samsung Auto Blocker during adb install, and adb on the presenter's work laptop are unverified; the install instructions must say what to do when each fails.
- Check beyond criteria (high risk): before the final build, someone who has not built the app follows the Ukrainian instructions literally on a Windows machine against the emulator or a test device.
- 2026-12-11: Release v2 is published.
- 2026-12-11: The presenter's feedback on v2 (bezel scrolling, scroll position on reopen) is expected this evening and will be folded into this story's final build.
- 2026-12-11: The Ukrainian install instructions already exist at `docs/presenter/install.uk.md`; the "install instructions" item (REQ-27, REQ-28) means reviewing that file against the final app, not writing it.
