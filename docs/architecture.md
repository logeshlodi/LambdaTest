# Architecture

How the parts of this repository fit together, what happens when one test runs, and what CI does with
every change. The same three diagrams are in each of these learning repositories, so you can compare them.
Words you do not know are in the [glossary](learning/glossary.md). The reasons behind each part are in
[framework design](framework-design.md).

## 1. The parts

The framework is in `src/main`, the tests in `src/test`. Arrows show who uses whom.

```mermaid
flowchart TB
  subgraph Tests[src/test: one package per lesson]
    L0[lesson00_cricket_worked_example]
    L1[lesson01_script<br/>the assignment as one script]
    L2[lesson02 to lesson05, lesson07<br/>page objects, waits, data, listeners, controls]
    L6[lesson06_playwright]
    OFF[offline: no-browser checks]
  end
  subgraph Support[support]
    BT[BaseTest<br/>fresh browser per test, always quits]
    DC[DriverContext<br/>ThreadLocal: one browser per thread]
    PS[PracticeSite<br/>serves the practice pages on 127.0.0.1]
  end
  subgraph Main[src/main: the framework]
    PO[pages: page objects<br/>BasePage, ScoreboardPage, ...]
    DF[DriverFactory]
    ET[ExecutionTarget<br/>LOCAL, GRID, LAMBDATEST]
    CFG[FrameworkConfig<br/>config.properties and -D]
    CR[LambdaTestCredentials<br/>LT_USERNAME, LT_ACCESS_KEY]
    LTO["LambdaTestOptionsFactory<br/>LT:Options"]
  end
  L0 & L2 --> BT --> DC --> DF
  L0 & L2 --> PO
  L0 & L2 --> PS
  L1 --> DF
  DF --> ET
  ET --> CFG & CR
  DF --> LTO
  DF -->|LOCAL| LB[Browser on this computer<br/>Selenium Manager finds the driver]
  DF -->|GRID| GR[(Selenium Grid in Docker)]
  DF -->|LAMBDATEST| LT[(LambdaTest cloud)]
  L6 --> LT
  LT -. tunnel .-> PS
```

Three decisions hold it together:

- **The test never decides where the browser runs.** `DriverFactory` asks `ExecutionTarget`, which reads the
  settings and the two environment variables. One test runs on a laptop, a Grid and the cloud unchanged.
- **Keys stay in the environment.** `LambdaTestCredentials` reads only `LT_USERNAME` and `LT_ACCESS_KEY`, and
  its `toString()` hides the key. Nothing in a file, nothing in a log.
- **Local practice pages.** The default run needs no public site, so it gives the same result every time.
  On the cloud, the tunnel lets the remote browser reach the same pages.

## 2. What happens when one test runs

The worked example's "a FOUR off the next ball" test, from start to finish.

```mermaid
sequenceDiagram
  autonumber
  participant N as TestNG (suites/cricket.xml)
  participant B as BaseTest and DriverContext
  participant F as DriverFactory
  participant T as CricketScoreboardTest
  participant P as ScoreboardPage
  participant W as Browser (local, Grid or LambdaTest)
  participant S as PracticeSite
  participant L as CloudStatusListener
  N->>T: @BeforeClass: on LambdaTest without the tunnel, skip
  N->>B: @BeforeMethod startBrowser
  B->>F: start(Chrome, latest, Windows 11)
  F-->>B: a WebDriver for this thread
  N->>T: @Test nextBallIsAFour()
  T->>S: url("cricket-scoreboard.html"), started once on a free port
  T->>P: open(url)
  P->>W: get(url), wait for the score
  T->>P: bowlNextBall()
  P->>W: click, wait until the overs change
  T->>P: score(), battingCell("Rohan Iyer", "R")
  T->>T: assertThat(...) pass or fail
  N->>L: afterInvocation, browser still open
  alt on LambdaTest
    L->>W: lambda-status=passed or failed
  end
  alt the test failed
    L->>W: screenshot into target/screenshots
  end
  N->>B: @AfterMethod quitBrowser
  N->>N: write target/surefire-reports
```

## 3. What CI does with every change

[`.github/workflows`](../.github/workflows) runs on every pull request and every push to `main`.

```mermaid
flowchart LR
  PR[Pull request or push] --> CI
  PR --> DOCS[Docs check<br/>links, Markdown, diagrams, workflows]
  PR --> SEC[Security<br/>CodeQL, secrets in new commits,<br/>new dependencies]
  subgraph CI[CI workflow]
    OFF[Offline checks<br/>no-browser suite, StrikeRateTest]
    PW[Playwright<br/>local Chromium]
    BR[Browsers: Chrome, Firefox, Edge<br/>Ubuntu and Windows<br/>certification, lessons, controls, cricket]
    GR[Grid in Docker<br/>certification, lessons, cricket]
    LV[Live sites<br/>not blocking]
  end
  CI --> SUM[Test summary on the run's page]
  CI --> ART[Reports and screenshots<br/>as artifacts]
  WK[Weekly, Monday, or Run workflow] --> LV
  WK --> LTC[LambdaTest grid<br/>needs the LT secrets, not blocking]
  DB[Dependabot, weekly] --> PR
```

- **Blocking checks** must be green before a pull request is merged: offline, Playwright, the browser matrix,
  the Grid job, the docs check and security.
- **Not blocking:** the live-site job, because public sites change or show bot checks, and the LambdaTest job,
  which runs weekly and on "Run workflow" only and stops with a message when the secrets are missing. Pull
  requests never need a LambdaTest key.
- Every test step writes a short summary (passed, failed, skipped) on the run's page, and the reports and
  screenshots are kept as artifacts.

## See also

- [Learning order](learning/README.md) and [start here](learning/start-here.md)
- [Enhancement plan](enhancement-plan.md): what to improve next
- [Framework design](framework-design.md): why each pattern is used
