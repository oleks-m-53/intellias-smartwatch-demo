---
id: 2
type: story
title: "Persistence and metrics"
parent: epic-smartwatch-demo
covers: [REQ-12, REQ-13, REQ-14, REQ-15, REQ-16, REQ-17, REQ-18, REQ-19, REQ-20]
okrs: []
invariants: [INV-1, INV-2, INV-3, INV-4, INV-5, INV-6, INV-7, INV-8, INV-9, INV-10, INV-11, INV-12, INV-13, INV-14]
context: [docs/brief.md]
after: [1]
refined: true
hitl: false
risk: medium
tracker_id: "3"
remote: "https://github.com/oleks-m-53/intellias-smartwatch-demo/issues/3"
tracker_status: in-progress
assignee: "oleks-m-53"
---

# Persistence and metrics

## Description

The answer is stored on the watch, reopening the app shows it with a Change action, and a metrics screen shows demo steps and heart rate that scroll by touch and bezel. It builds on the screens and project of story 1.

## Requirements

- **REQ-12 — Store answer:** WHEN the presenter taps a face, the app shall store the answer and its date on the watch.
- **REQ-13 — Survive restart:** The stored answer shall survive an app restart and a watch reboot.
- **REQ-14 — Reopen:** WHEN the app opens with a saved answer, the app shall show the saved answer with the confirmation.
- **REQ-15 — Change action:** WHILE the app shows a saved answer, the app shall offer a "Change" action.
- **REQ-16 — Change returns:** WHEN the presenter taps "Change", the app shall show the question screen.
- **REQ-17 — Metrics screen:** WHEN the presenter scrolls or swipes from the confirmation, the app shall show today's steps and last heart rate.
- **REQ-18 — Demo values:** The metrics screen shall show fixed demo values defined in one place in the code.
- **REQ-19 — Touch scroll:** The metrics screen shall scroll by touch.
- **REQ-20 — Bezel scroll:** The metrics screen shall scroll by rotating bezel or crown input.

## Invariants & Boundaries

- Binding invariants: `INV-1` (standalone), `INV-2` (offline), `INV-3` (no permissions), `INV-4` (no services), `INV-5` (stack), `INV-6` (versions verified), `INV-7` (editable texts), `INV-8` (editable colours), `INV-9` (round display), `INV-10` (no pixel sizes), `INV-11` (launch time), `INV-12` (watch builds), `INV-13` (version code), `INV-14` (public repository).
- Must not add: real sensor data or any health permission; the metrics are demo values only (INV-3).
- Must not change: the question and confirmation texts and the 48 dp faces from story 1.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| REQ-12, REQ-14, REQ-15 | Tap a face, close the app, reopen it | Saved answer with the confirmation and a "Change" action | Screenshot |
| REQ-13 | Tap a face, then cold-boot the emulator and reopen the app | The saved answer is still shown | Screenshot after reboot |
| REQ-16 | Tap "Change" | The question screen | Screenshot |
| REQ-17, REQ-18 | Swipe or scroll from the confirmation | Steps and heart rate with the demo values from the one definition in the code | Screenshot and code review |
| REQ-19 | Drag the metrics screen | The content scrolls | Emulator check |
| REQ-20 | Rotary input on the emulator (extended controls) | The content scrolls | Emulator check |
| INV-2, INV-3 | Merged manifest of the debug build | No `<uses-permission>` entries, INTERNET included | `app/build/intermediates/merged_manifests/debug/` review |
| INV-7, INV-8 | Code review | Every visible text in `strings.xml`; every colour from one definition | Review in the pull request |
| INV-9, INV-10 | Screenshots on the Large Round emulator; layout code | Nothing clipped by the round edge; no `px` sizes | Screenshot and review |
| INV-11 | `adb shell am start -W` on the launcher activity (emulator, indicative) | `TotalTime` reported in the pull request | Shell |
| INV-13, INV-14 | `versionCode`; pull request title, body and commits | versionCode higher than the last delivered build; no names, IPs, serials or pairing codes | Review in the pull request |

Verify: Tap a face, restart the emulator, reopen the app and see the saved answer with Change; scroll to the metrics screen with the rotary input. `./gradlew assembleDebug` passes and the pull request carries a screenshot of each screen.

## References

- parent — _bmad-output/epic-smartwatch-demo/epic-smartwatch-demo.md, section Requirements
- brief — docs/brief.md, sections Demo scenario, Functional requirements, Verification and wording

## Notes

- 2026-12-11 — Release v1 was installed and runs on the presenter's Galaxy Watch7.
- Decision: 2026-12-11 — The system emoji faces render acceptably on the watch, so no vector faces are needed.
