# learn-selenium-lambdatest-cloud: LambdaTest Selenium 101

[![CI](https://github.com/logeshlodi/learn-selenium-lambdatest-cloud/actions/workflows/ci.yml/badge.svg)](https://github.com/logeshlodi/learn-selenium-lambdatest-cloud/actions/workflows/ci.yml)
![Java 25](https://img.shields.io/badge/Java-25-blue)
![Selenium 4.55](https://img.shields.io/badge/Selenium-4.55-green)
![TestNG 7.13](https://img.shields.io/badge/TestNG-7.13-orange)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A learning repository built from the **LambdaTest Selenium 101 certification** assignment
(LambdaTest is now called TestMu AI). One small test suite runs, unchanged, on three kinds of
browser:

| Where | How it is chosen | What it opens |
|---|---|---|
| A browser on your machine | the default | a local copy of the playground pages |
| A Selenium Grid in Docker | `-Dgrid.url=http://localhost:4444` | the same local pages |
| The LambdaTest cloud | `LT_USERNAME` and `LT_ACCESS_KEY` set | the live Selenium Playground |

It starts with the assignment as one plain script and builds up, lesson by lesson, to page
objects, data-driven tests, listeners, retries and parallel runs.

## New here? Start with the beginner kit

Never tested software, or never written Java? Go to **[Start here](docs/learning/start-here.md)**. It
picks a path for you (school student, fresher, manual tester, automation engineer) and tells you what
to skip for now.

| You want | Read |
| --- | --- |
| The order to learn in, step by step | [Learning order](docs/learning/README.md): Read, Run, Try and Check for each step |
| Your first real test, explained slowly | [Worked example: a live cricket scoreboard](docs/learning/worked-example-cricket.md), locally, on a Grid and on LambdaTest |
| Plain-English chapters with cricket comparisons | [Chapter 0: start from zero](docs/learning/00-start-from-zero.md) to [Chapter 5](docs/learning/05-grid-cloud-and-ci.md) |
| Commands and code on one page | [Cheat sheet](docs/cheat-sheet.md) |
| Any word you do not know | [Glossary](docs/learning/glossary.md) |
| How the parts fit together | [Architecture](docs/architecture.md): three diagrams |
| What to improve next | [Enhancement plan](docs/enhancement-plan.md) |

## Learning objectives

- Write a first Selenium WebDriver test with TestNG, then refactor it into page objects.
- Use explicit and fluent waits, hard and soft assertions, and the browser's own form checks.
- Drive tests from data with `@DataProvider` and a builder.
- Run one suite on several browsers in parallel from `suites/certification.xml`.
- Run the same tests on a local browser, a Selenium Grid and a cloud grid, with credentials kept
  out of the code.
- Hook into TestNG with listeners and retry analyzers.
- Run the same check with Playwright for Java, on a local Chromium or on LambdaTest, and compare it with Selenium.

## Technology stack

| Tool | Version | Role |
|---|---|---|
| Java | 25 (21 or newer works) | Language |
| Maven | 3.10.3 through the wrapper | Build |
| Selenium WebDriver | 4.55.0 | Browser automation; Selenium Manager finds the drivers |
| TestNG | 7.13.0 | Test runner, suites, parameters, data providers, listeners |
| AssertJ | 3.27.7 | Assertions |
| SLF4J | 2.0.20 | Logging |
| Docker Compose | Selenium Grid 4 images | Local Grid |
| GitHub Actions | | CI on Chrome, Firefox and Edge, Ubuntu and Windows |

## Folder structure

Diagrams of the parts, of one test run and of CI are in [docs/architecture.md](docs/architecture.md).
The folders:

```
.
├── suites/                 # TestNG suites
│   ├── certification.xml   # the certification suite: 4 browser/platform pairs in parallel (default)
│   ├── cricket.xml         # the beginner kit's cricket worked example (18 tests)
│   ├── lessons.xml         # lessons 2-5, three tests at a time
│   └── offline.xml         # checks that need no browser
├── docker-compose.yml      # Selenium Grid: hub + Chrome + Firefox nodes
├── src/main/java/io/github/logeshlodi/lambdatest
│   ├── config/             # FrameworkConfig (config.properties + -D), LambdaTestCredentials (env only)
│   ├── driver/             # DriverFactory, ExecutionTarget, BrowserOptionsFactory, LambdaTestOptionsFactory, PlaywrightCloudEndpoint
│   └── pages/              # page objects for the three playground pages and the cricket scoreboard
├── src/main/resources/config.properties
├── src/test/java/io/github/logeshlodi/lambdatest
│   ├── lesson00_cricket_worked_example/ # the beginner kit: a live cricket scoreboard, tested step by step
│   ├── lesson01_script/    # lesson 1: the assignment as one script
│   ├── lesson02_page_objects/ # lesson 2: the same scenarios with page objects (By locators and PageFactory)
│   ├── lesson03_waits_assertions/
│   ├── lesson04_data_driven/
│   ├── lesson05_listeners_retry/
│   ├── lesson06_playwright/  # lesson 6: the Simple Form checks with Playwright for Java, local or on LambdaTest
│   ├── lesson07_controls/  # lesson 7: one test for every common web control, live practice sites or local copies
│   ├── offline/            # unit tests with no browser
│   └── support/            # BaseTest, DriverContext (ThreadLocal), PracticeSite (local web server)
├── src/test/resources/practice-site/   # local copy of the playground pages, and of lesson 7's pages (one folder per site)
├── src/test/resources/data/            # test data (cricket-batters.csv)
└── docs/                   # beginner kit (learning/), cheat sheet, architecture, roadmap, interview prep, design, setup
```

## Quick start

Prerequisites: a JDK 21 or newer and at least one of Chrome, Firefox or Edge. Docker only for the
Grid. No Maven install: `./mvnw` (or `mvnw.cmd` on Windows) downloads it.

```
git clone https://github.com/logeshlodi/learn-selenium-lambdatest-cloud.git
cd learn-selenium-lambdatest-cloud
./mvnw test                      # suites/certification.xml on local Chrome
```

On JDK 21 add `-Djava.release=21` to every command.

## Running tests

| Command | What runs |
|---|---|
| `./mvnw test` | `suites/certification.xml`: lesson 1 four times in parallel |
| `./mvnw test -Dheadless=true` | the same without a visible window (what CI does) |
| `./mvnw test -Dlocal.browser=firefox` | on Firefox (or `edge`) |
| `./mvnw test -Dsuite=suites/lessons.xml` | lessons 2 to 5 |
| `./mvnw test -Dsuite=suites/lessons.xml -Dgroups=smoke` | only tests tagged `smoke` |
| `./mvnw test -Dsuite=suites/offline.xml` | unit tests, no browser |
| `./mvnw test -Dsuite=suites/cricket.xml` | the cricket worked example (add `-Dgrid.url=...` for the Grid, or the LT keys and `-Dlt.tunnel=true` for the cloud) |
| `./mvnw test -Dtest=StrikeRateTest` | one class: the worked example's strike-rate checks, no browser |
| `./mvnw test -Dapp.url=https://www.lambdatest.com/selenium-playground/` | against the live playground |
| `./mvnw test -Dscript.site=demoqa` | lesson 1's three scenarios on demoqa.com's live practice pages (what the weekly live job runs) |
| `./mvnw test -Dsuite=suites/controls.xml` | lesson 7: every common web control on the live practice sites |
| `./mvnw test -Dsuite=suites/controls.xml -Dcontrols.site=local` | the same on the local copies (no internet; what the fast CI jobs run) |
| `docker compose up -d` then `./mvnw test -Dgrid.url=http://localhost:4444` | on the Grid |

Lesson 7 (added Dec 2026) covers text fields and buttons, drop-downs (single, multi, custom),
check boxes, radios and text areas, alerts and modals, nested frames and an iframe form, windows
and tabs, shadow DOM, double and right click, hover, drag and drop, a slider, the keyboard,
scrolling, file upload and download, a date picker, static and paginated tables, elements that
come and go, basic authentication, cookies and storage, links and broken images, screenshots,
tooltips and geolocation. Its live pages are the-internet.herokuapp.com, Selenium's own test pages
on selenium.dev, jQuery UI's demos and LetCode's advanced table, chosen because they serve browsers
on CI machines (the playground shows them a bot check). On LambdaTest the same suite runs on the
live pages with your `LT_USERNAME` and `LT_ACCESS_KEY`.

One class or method: run it from the IDE as a TestNG test, or write a small suite file and pass
it with `-Dsuite=`.

### On LambdaTest

1. Copy your user name and access key from your LambdaTest profile (Account Settings).
2. Set them as environment variables, never in a file:

   ```
   export LT_USERNAME=your-user-name        # PowerShell: $env:LT_USERNAME="your-user-name"
   export LT_ACCESS_KEY=your-access-key     # PowerShell: $env:LT_ACCESS_KEY="your-access-key"
   ./mvnw test
   ```

3. Watch the runs on the LambdaTest Automation dashboard, under the build "Selenium 101 certification".

To test the local practice pages on the cloud, start the LambdaTest Tunnel and add
`-Dlt.tunnel=true` (see [setup](docs/setup-and-troubleshooting.md#lambdatest-tunnel)).

## CI checks

[`ci.yml`](.github/workflows/ci.yml) runs the offline checks, Playwright, the browser matrix and the Grid on
every change, and the live-site and LambdaTest jobs weekly (not blocking). [`docs.yml`](.github/workflows/docs.yml)
checks the documentation: relative links and anchors, Markdown rules, every Mermaid diagram and the workflow
files. [`security.yml`](.github/workflows/security.yml) runs CodeQL on the Java code and the workflows, scans
the commits of each change for secrets, and reviews new dependencies on pull requests. Every test step writes a
short summary (passed, failed, skipped) on the run's page.

## Reports

- `target/surefire-reports/index.html`: TestNG's HTML report; `emailable-report.html` is a one-page summary.
- `target/surefire-reports/testng-results.xml`: machine-readable results.
- `target/screenshots/`: a screenshot of every failed lesson test.
- In CI each job uploads these as artifacts.

## Configuration

Defaults are in `src/main/resources/config.properties`. Any key can be overridden with `-Dkey=value`.

| Key | Default | Meaning |
|---|---|---|
| `local.browser` | `chrome` | `chrome`, `firefox` or `edge` for local and Grid runs |
| `headless` | `false` | no visible browser window |
| `target` | (automatic) | force `local`, `grid` or `lambdatest` |
| `grid.url` | (empty) | Selenium Grid hub |
| `app.url` | (empty) | start page; empty means local pages, or the live site on LambdaTest |
| `script.site` | `playground` | where lesson 1 runs: `playground` (the start page above) or `demoqa` (demoqa.com Text Box, Slider, Practice Form) |
| `lt.build`, `lt.tunnel`, `lt.tunnel.name` | | LambdaTest build name and tunnel |
| `wait.seconds` | `15` | explicit wait timeout |
| `retry.count` | `1` | retries for tests that use `RetryOnceAnalyzer` |

## Learning roadmap and interview preparation

- [Beginner kit](docs/learning/start-here.md): start here, learning order, chapters 0 to 5, cricket worked example, glossary.
- [Learning roadmap](docs/learning-roadmap.md): the lessons in order, with exercises.
- [Interview preparation](docs/interview-prep.md): questions from beginner to advanced, real scenarios and common mistakes.
- [How to explain this repo in an interview](docs/interview-prep.md#how-to-explain-this-repo-in-an-interview): a two-minute answer, design choices, one problem solved, follow-up questions and what to improve.
- [Framework design](docs/framework-design.md): why each pattern is used, and when not to use it.
- [Setup and troubleshooting](docs/setup-and-troubleshooting.md): IDEs, Docker, LambdaTest, the tunnel, common errors.
- [Modernization report](docs/modernization-report.md): what changed in December 2026 and why, with validation results.

## Best practices shown here

- No credentials in code: environment variables and CI secrets only.
- Explicit waits, no `Thread.sleep`, no global implicit wait.
- One browser per test, created by a factory; `ThreadLocal` for parallel runs.
- Stable locators (ids, names) over text-based XPath.
- A local copy of the demo pages so CI does not depend on someone else's site; a weekly live job
  (also on pull requests) runs every browser test on a live site and fails if any was skipped.
  The live playground shows CI browsers a bot check after the first pages of a session, so that job
  runs lesson 1 on demoqa.com's similar pages and lessons 2 to 5 on the playground.
- A bot check on a live site skips the test with a clear reason; it is never worked around.

## Future enhancements

See the last section of the [modernization report](docs/modernization-report.md#future-improvements).

## License

[MIT](LICENSE). The Selenium Playground pages belong to LambdaTest (TestMu AI); `src/test/resources/practice-site` is a small stand-in written for these tests, not a copy of their code.
