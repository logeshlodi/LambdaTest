# Changelog

## Unreleased

### Beginner kit (January 2027)
- The same layout as in the other learning repositories. `docs/learning/`: [start here](docs/learning/start-here.md),
  a [learning order](docs/learning/README.md) with Read, Run, Try and Check for each step, chapters 0 to 5 in plain
  English with a cricket comparison for every idea, a [chapter template](docs/learning/chapter-template.md) and a
  [glossary](docs/learning/glossary.md).
- A worked example on a live cricket scoreboard: the practice page `practice-site/cricket-scoreboard.html`, the test
  data `data/cricket-batters.csv`, the page object `pages/ScoreboardPage`, and `lesson00_cricket_worked_example`
  (`StrikeRateTest` with no browser, 8 tests, and `CricketScoreboardTest` in a browser, 10 tests) in
  `suites/cricket.xml`. It runs locally, on the Grid, and on LambdaTest through the tunnel (skipped with a reason
  without it). Teams and players are made up.
- [Cheat sheet](docs/cheat-sheet.md), [architecture](docs/architecture.md) with three Mermaid diagrams, and an
  [enhancement plan](docs/enhancement-plan.md).
- CI: the offline job also runs `StrikeRateTest`; the browser and Grid jobs run `suites/cricket.xml`; new
  `docs.yml` (links and anchors, Markdown rules, Mermaid diagrams, actionlint) and `security.yml` (CodeQL for Java
  and the workflows, gitleaks on each change's commits, dependency review); a test summary after every test step.

### Lesson 7: every common control (December 2026)
- `lesson07_controls` and `suites/controls.xml`: 19 test classes (38 tests), one per common web control, on
  live practice sites (the-internet, selenium.dev's test pages, jQuery UI's demos, LetCode) by default and on
  local copies with `-Dcontrols.site=local` (`support.ControlsSite`). The browser jobs run the copies on Chrome,
  Firefox and Edge; the live job runs the live pages and counts 38 of 38; the LambdaTest job runs them on the
  cloud grid when the `LT_*` secrets are set.

### Playwright on the same cloud (December 2026)
- Lesson 6, `lesson06_playwright/PlaywrightSimpleFormTest`: the Simple Form checks with Playwright for Java 1.66.1.
  With `LT_USERNAME` and `LT_ACCESS_KEY` set it connects to LambdaTest (`wss://cdp.lambdatest.com/playwright`) and
  opens the live playground, and marks the session passed or failed; without them it runs on a local headless
  Chromium against the local page. `suites/playwright.xml` and a new CI job run it.
- `driver/PlaywrightCloudEndpoint` builds the WebSocket address from capabilities under `LT:Options`; its
  `toString()` hides the access key. `offline/PlaywrightCloudEndpointTest` covers it (3 tests).
- The idea comes from the bookmarked ortoniKC/LambdaTest-Playwright-Java (MIT); the code is new and keeps the
  keys in the environment.

### Restored from the old version
- PageFactory page object: the original `SimpleFormDemo` used `@FindBy` with
  `PageFactory.initElements` (in static fields behind a singleton). `pages/SimpleFormFactoryPage`
  brings that style back with instance fields and explicit waits, and
  `lesson02_page_objects/PlaygroundPageFactoryTest` runs TS01 with it in `suites/lessons.xml`
  (13 lesson tests; the live CI check now expects 13).

### Shared naming convention
- Package `com.lodi.lambdatest` to `io.github.logeshlodi.lambdatest`; lesson packages `tNN_topic` to
  `lessonNN_topic` (for example `t01_script` to `lesson01_script`).
- TestNG suites moved to `suites/`: `testng.xml` to `suites/certification.xml` (still the default suite),
  `lessons.xml` to `suites/lessons.xml`, `offline.xml` to `suites/offline.xml`. Use `-Dsuite=suites/lessons.xml`.
- Maven artifactId `lambdatest-selenium-101` to `learn-selenium-lambdatest-cloud` (groupId and versions unchanged).
- Classes named for their role: `Settings` to `FrameworkConfig` (test `FrameworkConfigTest`), `BrowserOptions` to
  `BrowserOptionsFactory`, `LambdaTestOptions` to `LambdaTestOptionsFactory`, `PlaygroundHome` to
  `PlaygroundHomePage`, `RetryOnce` to `RetryOnceAnalyzer` (test `RetryOnceAnalyzerTest`).
- Clearer variable names: `lt` to `lambdaTestOptions`, `caps` to `capabilities`, `js` to `javascript`, and
  descriptive names for the elements in lesson 1 (`submitButton`, `sliderOutput`, `thanksMessage`, ...).
- Docs in lowercase kebab-case: `docs/learning-roadmap.md`, `interview-prep.md`, `framework-design.md`,
  `setup-and-troubleshooting.md`, `modernization-report.md`.
- CI, the pom, README, docs and Javadoc point at the new names. The repository URL stays the same until the
  repository itself is renamed. CI runs the same tests.

### Interview notes (December 29, 2026)

- Added "How to explain this repo in an interview" to `docs/interview-prep.md`: a two-minute answer, design choices and their trade-offs (including credentials kept in environment variables), one problem solved (the live job skipped by a bot check), follow-up questions and what to improve next. The README links it.

## 2026-12 modernization

### Live sites
- The live playground showed CI browsers a Cloudflare bot check from the second page of a session,
  so `testng.xml`'s four tests were skipped on every live run. `-Dscript.site=demoqa` runs lesson 1's
  three scenarios on demoqa.com (Text Box, Slider, Practice Form); the live CI job uses it, runs on
  pull requests too, and fails unless every live test ran and passed. Local, Grid and LambdaTest
  runs are unchanged.

### Phase 1: foundation
- Project moved from `Selenium_Java_101_Certification/` to the repo root; IDE files, `test-output/`
  reports, `.class` files and the empty Gitpod file removed.
- Build: Java 25 (`-Djava.release=21` works), Maven wrapper 3.10.3, Selenium 4.55.0, TestNG 7.13.0,
  AssertJ 3.27.7, SLF4J 2.0.20; Surefire 3.5.6 runs the suite files. WebDriverManager and the unused
  tunnel binary removed.
- `Settings`, `LambdaTestCredentials` (environment only), `DriverFactory` for local, Grid and
  LambdaTest runs, W3C `LT:Options` capabilities.
- Lesson 1: the original assignment, now failing on a failed check, with explicit waits, id
  locators, a width-independent slider move and made-up test data.
- `testng.xml`: current Chrome, Edge, Firefox and Safari in place of Chrome 88, Edge 87,
  Firefox 82 and Internet Explorer 11.
- Practice pages served over HTTP; `offline.xml`; `docker-compose.yml` Grid; CI on four browser
  jobs plus Grid, with weekly live-site and LambdaTest jobs.
- Edge on Linux CI: sandbox helper fix, first-run flags and a warm-up start.
- `LiveSiteCheck`: a live-site bot check skips the test instead of failing it. `FailureDetails`
  logs the page of every failed test.

### Phase 2: learning path
- Page objects (`pages`), lessons 2 to 5 (page objects, waits and assertions, data-driven tests,
  listeners and retries), `BaseTest`, `DriverContext`, `lessons.xml`, the `smoke` group.

### Phase 3: documentation
- README, learning roadmap, interview preparation, framework design, setup and troubleshooting,
  modernization report; contributing guide, security policy, templates, CODEOWNERS.
- MIT licence.

## 2026-12-23
- LambdaTest credentials removed from the test class (read from `LT_USERNAME` / `LT_ACCESS_KEY`),
  first CI workflow, local practice pages, SLF4J backend from the laptop files.

## 2022-2024
- Original Selenium 101 certification assignment and dependency updates.
