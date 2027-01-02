# Chapter 4: many tests at once (roadmap steps 12 to 15 and 19)

## About this chapter

- **Read time:** 25 minutes
- **Level:** Intermediate
- **You need first:** [Chapter 3](03-waits-checks-and-data.md)
- **By the end you can:** explain what a listener does, when a retry helps and when it hides a problem, and
  how several browsers run at the same time without getting in each other's way

## The big picture

```mermaid
flowchart TB
  S["Suite file: parallel=methods, thread-count=3"] --> T1[Thread 1]
  S --> T2[Thread 2]
  S --> T3[Thread 3]
  T1 --> D1[Own browser<br/>DriverContext]
  T2 --> D2[Own browser]
  T3 --> D3[Own browser]
  D1 & D2 & D3 --> P[PracticeSite<br/>step 19: local pages]
  L[Listener<br/>step 12] -.after each test.-> D1 & D2 & D3
  R[Retry analyzer<br/>step 13] -.on failure.-> T1
```

## Idea: listeners and screenshots on failure (step 12)

### What it is

A **listener** is code that TestNG runs around every test, without the test knowing. It is added once in
the suite file, not in each test.

### Why we need it

Some work should happen after every test: save a screenshot when it fails, or tell LambdaTest whether the
session passed. Copying that into 100 tests would be 100 chances to forget.

### Cricket comparison

The stump camera. Nobody asks it to record a run-out; it records every ball. When there is a close call,
the replay is already there.

### In this repository

[`CloudStatusListener`](../../src/test/java/io/github/logeshlodi/lambdatest/lesson05_listeners_retry/CloudStatusListener.java)
runs in `afterInvocation`, while the browser is still open. On a failure it saves a picture to
`target/screenshots`. On LambdaTest it also runs `lambda-status=passed` or `failed`, so the dashboard shows
the right result. [`suites/lessons.xml`](../../suites/lessons.xml) and [`suites/cricket.xml`](../../suites/cricket.xml)
register it under `<listeners>`.

### Common mistake

Taking the screenshot in an `@AfterMethod` that runs after the browser is already closed. This listener
uses `afterInvocation` for exactly that reason.

## Idea: retries (step 13)

### What it is

A **retry analyzer** tells TestNG to run a failed test again, up to a limit. TestNG reports the failed try
as skipped and the last try as the result.

### Why we need it

A cloud machine or a live site sometimes fails for reasons outside your test, such as a slow network.

### Cricket comparison

The Decision Review System. A team gets a limited number of reviews for a decision that might be wrong. Use
every review on every decision and you have none left when it matters, and you learn nothing about your
own judgement.

### In this repository

[`RetryOnceAnalyzer`](../../src/test/java/io/github/logeshlodi/lambdatest/lesson05_listeners_retry/RetryOnceAnalyzer.java)
retries up to `-Dretry.count` times (default 1).
[`RetryOnceAnalyzerTest`](../../src/test/java/io/github/logeshlodi/lambdatest/offline/RetryOnceAnalyzerTest.java)
fails once on purpose and passes on the retry: run `./mvnw test -Dsuite=suites/offline.xml`.

### Common mistake

Adding retries to every test to make the build green. A retry hides a flaky test instead of fixing it. Look
at every test that needed one.

## Idea: parallel runs and `ThreadLocal` (step 14)

### What it is

`parallel="methods"` with `thread-count="3"` in a suite file runs three test methods at the same time.
A **`ThreadLocal`** keeps one value per thread, so each running test has its own browser.

### Why we need it

Ten tests of one minute each take ten minutes one after another, and about four minutes three at a time.
On a cloud grid with many browsers, parallel runs are the main reason to use it.

### Cricket comparison

Three nets running at once at the academy. Each net has its own batter and its own bowler. If two batters
shared one net, they would get in each other's way. `ThreadLocal` gives each batter a net.

### In this repository

- [`DriverContext`](../../src/test/java/io/github/logeshlodi/lambdatest/support/DriverContext.java) keeps the
  browser in a `ThreadLocal<WebDriver>`.
- [`BaseTest`](../../src/test/java/io/github/logeshlodi/lambdatest/support/BaseTest.java) starts a fresh
  browser before each test method and quits it after, even on failure.
- `CricketScoreboardTest` makes its `ScoreboardPage` a local variable, not a field, for the same reason.

### Common mistake

Keeping the driver in a `static` field. The first version of this repository did that, and its four parallel
tests all fought over one browser.

## Idea: cross-browser runs (step 15)

### What it is

Running the same tests on several browsers: Chrome, Firefox and Edge here, and on LambdaTest any browser and
platform the suite file names.

### Why we need it

Browsers do not show pages in exactly the same way. A form that works in Chrome can break in Firefox.

### Cricket comparison

A batter who scores runs at home and away. Playing well on one kind of pitch is not enough; the test is
whether the technique works on all of them.

### In this repository

- Local: `./mvnw test -Dsuite=suites/lessons.xml -Dlocal.browser=firefox` (or `edge`).
- [`suites/certification.xml`](../../suites/certification.xml) has four `<test>` blocks, each with a
  `browser`, `version` and `platform` parameter. On LambdaTest each gets exactly that pair.
- CI runs the lessons on Chrome, Firefox and Edge, on Ubuntu and Windows.

### Common mistake

Expecting the same pixel positions in every browser. Check what the page shows (text, values), not where
things are drawn.

## Idea: a local practice site (step 19)

### What it is

[`PracticeSite`](../../src/test/java/io/github/logeshlodi/lambdatest/support/PracticeSite.java) serves the pages
in [`practice-site`](../../src/test/resources/practice-site) on `127.0.0.1` with the JDK's own web server.
The pages keep the same ids as the live LambdaTest playground.

### Why we need it

A public demo site can change, go down or show a "prove you are human" check. Then your tests fail for
reasons that have nothing to do with your code. Local pages give the same result every time.

### Cricket comparison

Practising in your own nets instead of waiting for a match ground to be free. The nets are always there,
and the pitch is the same every day.

### In this repository

[`PracticeSiteTest`](../../src/test/java/io/github/logeshlodi/lambdatest/offline/PracticeSiteTest.java) checks that
the pages are served. The worked example's
[`cricket-scoreboard.html`](../../src/test/resources/practice-site/cricket-scoreboard.html) lives there too.

### Common mistake

Opening the pages as `file://` paths. A browser on a Grid or in the cloud cannot see files on your disk, but
it can open a web address.

## Try it yourself

1. Set `thread-count="6"` in `suites/lessons.xml` and time `./mvnw test -Dsuite=suites/lessons.xml`. What
   happens to the run time, and to your computer? Put it back.
2. In the worked example, change one expected score in `CricketScoreboardTest` and run
   `./mvnw test -Dsuite=suites/cricket.xml`. Find the screenshot in `target/screenshots`.
3. Run `./mvnw test -Dsuite=suites/cricket.xml -Dlocal.browser=firefox`.

## Quiz

1. Why does `CloudStatusListener` use `afterInvocation` and not `@AfterMethod`?
   <details><summary>Answer</summary><code>afterInvocation</code> runs while the browser is still open, so it can take a screenshot and set the LambdaTest status before <code>@AfterMethod</code> quits the browser.</details>
2. When is a retry a bad idea?
   <details><summary>Answer</summary>When it is used to hide a flaky test. A retry is for rare failures outside your control, and every retried test still needs a look.</details>
3. What does `ThreadLocal<WebDriver>` give each test?
   <details><summary>Answer</summary>Its own browser, even when three tests run at the same time on three threads.</details>
4. Why serve the practice pages over HTTP instead of opening the files?
   <details><summary>Answer</summary>A browser on a Grid or behind the LambdaTest Tunnel can open a web address but not a file on your disk.</details>

## Summary

- Listeners do the same job after every test: screenshots, cloud status.
- Retries are rare reviews, not a way to hide flaky tests.
- `parallel="methods"` plus `ThreadLocal` means one browser per running test.
- Cross-browser: check what the page says, not where it draws.
- Local practice pages make every run give the same answer.

## Next

[Chapter 5: Grid, cloud and CI](05-grid-cloud-and-ci.md). Interview questions are in
[interview prep section 3](../interview-prep.md#3-testng) and [section 9](../interview-prep.md#9-trade-offs-and-performance).
