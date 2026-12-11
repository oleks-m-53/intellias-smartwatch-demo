- source_plan: `_bmad-output/epic-smartwatch-demo/tickets/story-persistence-and-metrics-plan.md`
  summary: Check on the watch that reopening the app after scrolling to the metrics, or after Change, shows the saved answer with Change at the top of the list.
  evidence: Unverified on the watch, medium if true. On the Wear OS 6 emulator the activity is recreated on Home (LaunchState WARM) and the saved answer shows at the top; Samsung One UI Watch may keep the activity alive and restore the old list position.
- source_plan: `_bmad-output/epic-smartwatch-demo/tickets/story-persistence-and-metrics-plan.md`
  summary: Commit author metadata in this public repository carries a personal name, which conflicts with the literal wording of INV-14.
  evidence: Present on every commit since the first; the fix (a pseudonymous author identity for this repository, history unchanged or rewritten) is the owner's decision.
