# Enhancement plan

Where this repository stands, and what to improve next, in order. The same page is in each of these
learning repositories. Tick items off in the pull request that does them.

## Where it stands (January 2027)

| Area | State |
| --- | --- |
| Lessons | Lesson 0 (cricket worked example) to lesson 7 (every common control), all on local practice pages in CI |
| Where tests run | A local browser, a Selenium Grid in Docker and the LambdaTest cloud, with no code change |
| Browsers | Chrome, Firefox and Edge on Ubuntu, Chrome on Windows, Chrome and Firefox on the Grid; LambdaTest weekly |
| Beginner docs | [Start here](learning/start-here.md), [learning order](learning/README.md), six chapters, a [cricket worked example](learning/worked-example-cricket.md), [glossary](learning/glossary.md), [cheat sheet](cheat-sheet.md) |
| Architecture | [Three diagrams](architecture.md): the parts, one test run, CI |
| Interview prep | [interview-prep.md](interview-prep.md), plus a quiz in every chapter |
| CI | Offline, Playwright, browser matrix, Grid, live sites, LambdaTest, docs check, security scan, test summary |

## Done in the beginner-kit pull request

- [x] Beginner chapters that follow one [template](learning/chapter-template.md), with a cricket comparison for every idea
- [x] A worked example on a live cricket scoreboard: page, CSV data, page object and tests
  (`lesson00_cricket_worked_example`, `suites/cricket.xml`), run locally, on the Grid, and on LambdaTest through the tunnel
- [x] Start here, learning order with Read, Run, Try and Check, glossary and cheat sheet
- [x] Architecture page with Mermaid diagrams
- [x] Docs check workflow: Markdown, links and diagrams
- [x] Security workflow: CodeQL for Java and the workflows, a secret scan of new commits, a review of new dependencies
- [x] A test summary on every CI test step's page

## Next, in order

1. **The worked example on LambdaTest in CI.** Start the LambdaTest Tunnel in the weekly `lambdatest-cloud`
   job and run `suites/cricket.xml` with `-Dlt.tunnel=true`, so the same page is checked on a real cloud
   browser. Only with the `LT_*` secrets; skipped without them, as today.
2. **A cloud matrix for the cricket suite.** Add Safari on macOS and Firefox on Windows `<test>` blocks to a
   cloud-only suite, to show what a cloud grid gives that a laptop cannot.
3. **Allure report with the LambdaTest session link.** Attach the failure screenshot and the dashboard link
   of each cloud session to the failed step.
4. **More cricket pages for later lessons.** A fantasy-team form for lesson 4 (form checks and data rows),
   and a points table with sorting for lesson 7's tables, each with a page object and a local copy.
5. **Flaky-test report.** List the tests that passed only after `RetryOnceAnalyzer` retried them, in the run
   summary, so flaky tests are fixed instead of hidden.
6. **A chapter on debugging a failed cloud run:** the test summary, the artifacts, the LambdaTest video and
   network log, and running the same test locally.

## Not planned

- Keys in files, or a shared demo account: the keys stay in each person's environment and in CI secrets.
- Making the live-site or LambdaTest jobs blocking: other people's sites and a paid service must not turn
  every pull request red.
