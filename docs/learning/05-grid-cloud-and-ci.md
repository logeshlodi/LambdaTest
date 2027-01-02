# Chapter 5: Grid, cloud and CI (roadmap steps 16 to 18b and 20)

## About this chapter

- **Read time:** 30 minutes
- **Level:** Intermediate
- **You need first:** [Chapter 4](04-many-tests-at-once.md). Docker for the Grid; a free LambdaTest
  account only if you want to try the cloud.
- **By the end you can:** run the same tests on a Selenium Grid and on LambdaTest, explain the tunnel, and
  read what each CI job does

## The big picture

```mermaid
flowchart LR
  T[The same test] --> F[DriverFactory]
  F -->|"-Dgrid.url"| G[Selenium Grid in Docker<br/>step 16]
  F -->|LT keys set| C[LambdaTest cloud<br/>step 17]
  C -->|"-Dlt.tunnel=true"| TU[Tunnel to this computer<br/>step 18]
  TU --> P[Local practice pages]
  PW[Playwright for Java<br/>step 18b] -->|connect| C
  GH[GitHub Actions<br/>step 20] --> T
```

## Idea: a Selenium Grid in Docker (step 16)

### What it is

A **Selenium Grid** is a hub that receives browser requests and passes each one to a **node**, a machine
with browsers on it. [`docker-compose.yml`](../../docker-compose.yml) starts a hub, a Chrome node and a Firefox
node in Docker **containers**, small ready-made computers that run inside yours.

### Why we need it

It is the same idea as a cloud grid, but on machines you run yourself. It shows **remote execution**: the
test talks to `RemoteWebDriver` instead of starting a browser directly.

### Cricket comparison

The team's own academy with several nets. Players report to the head coach (the hub), who sends each one
to a free net (a node). Nobody picks a net themselves.

### In this repository

```bash
docker compose up -d                                   # Grid screen: http://localhost:4444/ui
./mvnw test -Dsuite=suites/cricket.xml -Dgrid.url=http://localhost:4444
docker compose down
```

With `grid.url` set, `ExecutionTarget` picks `GRID` and `DriverFactory` starts a `RemoteWebDriver`.

### Common mistake

On Docker Desktop (Windows, macOS) the browsers in the containers cannot reach `127.0.0.1` on your computer.
Add `-Dpractice.bind=0.0.0.0 -Dpractice.host=host.docker.internal`, as the comment in `docker-compose.yml` says.

## Idea: the LambdaTest cloud (step 17)

### What it is

LambdaTest (now called TestMu AI) runs real browsers on many operating systems. With `LT_USERNAME` and
`LT_ACCESS_KEY` set, `DriverFactory` asks its hub for the browser and platform in each `<test>` of the suite
file, with the wishes from `LT:Options`. The dashboard keeps a video, screenshots and the network log.

### Why we need it

You cannot keep every browser on every operating system yourself. A cloud grid has them ready, and runs many
at the same time.

### Cricket comparison

A neutral venue for a final. You do not build the stadium; you book it, play, and the broadcaster's replays
(the dashboard) are there for everyone to check afterwards.

### In this repository

```bash
export LT_USERNAME=your-user-name     # PowerShell: $env:LT_USERNAME="your-user-name"
export LT_ACCESS_KEY=your-access-key
./mvnw test                           # suites/certification.xml on four cloud browser and platform pairs
```

Find the build "Selenium 101 certification" on the Automation dashboard. More in
[setup](../setup-and-troubleshooting.md#lambdatest).

### Common mistake

Sharing a screenshot of your terminal after typing `export LT_ACCESS_KEY=...`. Anyone who reads it can use
your minutes. If a key is ever shown, make a new one on LambdaTest.

## Idea: the LambdaTest Tunnel (step 18)

### What it is

A cloud browser is far away and cannot open `127.0.0.1` on your computer. The **tunnel** is a small program
you start on your computer that opens a safe path from the cloud browser to your local pages. `-Dlt.tunnel=true`
tells the framework to use it.

### Why we need it

The worked example's scoreboard page exists only in this repository. Without the tunnel the cloud cannot see it.

### Cricket comparison

A live broadcast link from a local ground to the TV studio. The match is still played at the small ground,
but the studio can see every ball through the link.

### In this repository

`CricketScoreboardTest` checks this before any cloud browser starts: on LambdaTest without `-Dlt.tunnel=true` it
is skipped with a message that says how to start the tunnel. See
[setup: LambdaTest Tunnel](../setup-and-troubleshooting.md#lambdatest-tunnel).

### Common mistake

Setting `-Dlt.tunnel=true` without starting the tunnel program first. The cloud browser then waits for a path
that is not there and the session times out.

## Idea: Playwright for Java on the same cloud (step 18b)

### What it is

**Playwright** is another browser automation library. Its locators and checks wait by themselves, and it
connects to a cloud browser with one `connect` call over a **WebSocket**, a connection that stays open both ways.

### Why we need it

Many teams now use Playwright. Seeing the same check written both ways helps you compare them honestly.

### Cricket comparison

Red-ball and white-ball cricket. The same game and the same skills, different rules for how you play. You
understand each better after playing both.

### In this repository

[`PlaywrightSimpleFormTest`](../../src/test/java/io/github/logeshlodi/lambdatest/lesson06_playwright/PlaywrightSimpleFormTest.java)
runs on a local headless Chromium with no keys, and on LambdaTest with them.
[`PlaywrightCloudEndpoint`](../../src/main/java/io/github/logeshlodi/lambdatest/driver/PlaywrightCloudEndpoint.java)
builds the address and hides the key in `toString()`. Run: `./mvnw test -Dsuite=suites/playwright.xml`.

### Common mistake

Adding explicit waits to Playwright code out of Selenium habit. Its locators already wait; extra waits only
slow the test.

## Idea: CI with GitHub Actions (step 20)

### What it is

**CI** (continuous integration) is a server that builds and tests the code on every change.
[`.github/workflows/ci.yml`](../../.github/workflows/ci.yml) is the list of **jobs** GitHub Actions runs.

### Why we need it

A test that only runs on your laptop only protects you when you remember to run it. CI runs every test on
every pull request, the same way each time.

### Cricket comparison

The match referee's checks before every game: the ball, the pitch, the players' kit. It is not optional and
nobody can skip it because they are in a hurry.

### In this repository

- **Offline checks:** the no-browser suite and the worked example's `StrikeRateTest`.
- **Browsers:** certification, lessons, controls and the cricket suite on Chrome, Firefox and Edge, with local pages.
- **Grid:** the same suites on the Docker Grid.
- **Playwright:** lesson 6 on a local Chromium.
- **Live and LambdaTest:** weekly, not blocking. The LambdaTest job reads the keys from repository secrets and
  stops with a message when they are missing. No job prints a key.
- Every test step writes a short summary (passed, failed, skipped) on the run's page.

### Common mistake

Making the build depend on a live public site. When that site is down, every pull request goes red for a
reason that has nothing to do with the change. That is why the live jobs are not blocking.

## Try it yourself

1. Start the Grid and open `http://localhost:4444/ui` while `./mvnw test -Dsuite=suites/cricket.xml -Dgrid.url=http://localhost:4444`
   runs. Watch three sessions at once.
2. Run `./mvnw test -Dsuite=suites/playwright.xml` and compare `PlaywrightSimpleFormTest` with lesson 1: where did
   the waits go?
3. Open the latest CI run on GitHub and find the test summary for `suites/cricket.xml`.

## Quiz

1. What changes in the test code between a local run, a Grid run and a LambdaTest run?
   <details><summary>Answer</summary>Nothing. Only the settings change: <code>-Dgrid.url</code> for the Grid, the two <code>LT_</code> variables for LambdaTest.</details>
2. Why does the worked example need the tunnel on LambdaTest?
   <details><summary>Answer</summary>The scoreboard page is served on this computer. A cloud browser can reach it only through the tunnel.</details>
3. What does the LambdaTest CI job do when the secrets are missing?
   <details><summary>Answer</summary>It says so and stops without failing. The other jobs never need the keys.</details>
4. Why are the live-site jobs not blocking?
   <details><summary>Answer</summary>Live sites change or go down for reasons outside this code, so they must not turn every pull request red.</details>

## Summary

- A Grid is a hub plus nodes; `-Dgrid.url` sends the test there.
- LambdaTest needs only two environment variables; the code stays the same.
- The tunnel lets a cloud browser open pages on your computer.
- Playwright does the same job with built-in waiting and one `connect` call.
- CI runs every test on every change; live and cloud jobs are weekly and not blocking.

## Next

[Framework design](../framework-design.md) and the [interview prep](../interview-prep.md), especially
[section 6](../interview-prep.md#6-selenium-grid).
