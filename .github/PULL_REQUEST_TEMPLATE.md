## What and why

<!-- What changes, and why it is the better way. The lessons explain the why; so should this. -->

## Checks

- [ ] `./mvnw verify -Dsuite=suites/offline.xml` passes
- [ ] `./mvnw verify -Dheadless=true` passes (or CI is green)
- [ ] New or changed pages are also in `src/test/resources/practice-site`
- [ ] No credentials or real personal data in code or test data
- [ ] Docs updated (README, docs/) if behaviour or commands changed
