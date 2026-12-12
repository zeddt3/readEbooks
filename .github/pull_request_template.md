<!-- Title: Conventional Commits with task ID, e.g. "feat(reader): T1.6 open EPUB with Readium" -->

## Task
- Task ID: <!-- e.g. T1.6 (docs/plan.md) -->
- Spec IDs: <!-- e.g. F-READ-01, NFR-02 (docs/specs.md) -->
- Allowed modules (docs/plan.md "Module được sửa"): <!-- e.g. :engine:epub, :feature:reader -->

## Summary
<!-- What changed and why, in a few bullets. -->

## Acceptance tests passed
<!-- AT IDs and the test that covers each, e.g. AT-13 -> AT_13_highlightSurvivesFontChange() -->
- 

## Commands run
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
# plus the task's verification commands, e.g.
# ./gradlew :<module>:connectedDebugAndroidTest
# ./gradlew verifyRoborazziDebug
```

## Screenshots
<!-- Required when the UI changes (light + dark). Delete if no UI change. -->

## Open items
<!-- Follow-ups, known gaps; open questions go to docs/questions.md. -->

## Checklist
- [ ] Every AC of the related spec IDs is met
- [ ] No test deleted, no new `@Ignore`/`@Disabled`, no loosened threshold
- [ ] Only files inside the task's allowed modules changed (plus `docs/progress.md`, `docs/questions.md`)
- [ ] No interface change in `:core:model`, `:engine:api`, `:domain` unless the task says so
- [ ] No new dependency outside `gradle/libs.versions.toml`, no version bump
- [ ] User-visible strings in `strings.xml` (vi + en); each screen has a `@Preview`
- [ ] `docs/progress.md` updated; open questions recorded in `docs/questions.md`
