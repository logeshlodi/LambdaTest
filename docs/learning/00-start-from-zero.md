# Chapter 0: start from zero

## About this chapter

- **Read time:** 20 minutes
- **Level:** Beginner, no testing or programming needed
- **You need first:** nothing. A computer with this repository on it helps, see [Setup](../setup-and-troubleshooting.md).
- **By the end you can:** explain what testing, Selenium and a cloud grid are, and run your first tests

## The big picture

```mermaid
flowchart LR
  T[Your test code in Java] -->|commands| S[Selenium WebDriver]
  S --> Q{Where does the<br/>browser run?}
  Q -->|default| L[A browser on your computer]
  Q -->|grid.url set| G[A Selenium Grid]
  Q -->|LambdaTest keys set| C[A browser in the LambdaTest cloud]
  L & G & C -->|the page| W[A web page]
  W -->|what the browser sees| T
  T --> R{Pass or fail?}
```

Your test tells Selenium what to do. Selenium tells a browser. That browser can be on your own
computer, on a Grid of machines, or far away in the LambdaTest cloud. The test code is the same
every time; only the place where the browser runs changes.

## Idea: software testing

### What it is

Testing means checking that software does what it should. You try it, you compare what happens
with what should happen, and you report any difference.

### Why we need it

Software is written by people, and people make mistakes. A bug found by a tester costs a little.
The same bug found by a customer costs money, time and trust.

### Cricket comparison

Think of the third umpire. The on-field umpire gives a decision, and the third umpire checks it
against the replay before it counts. A tester is the third umpire for software: nothing goes out
until someone has checked it against what should happen.

The comparison stops here: an umpire checks one decision, while a tester checks the same things
again and again, every time the software changes.

### In this repository

Every Java class ending in `Test` under `src/test/java` is one set of checks. Open
[`StrikeRateTest.java`](../../src/test/java/io/github/logeshlodi/lambdatest/lesson00_cricket_worked_example/StrikeRateTest.java):
it checks that a batter's strike rate is worked out the way a scorecard shows it.

### Common mistake

Believing that "no bugs found" means "no bugs". Testing shows that bugs are there. It can never
prove that none are left. Good testers choose their checks so that the important bugs are found first.

## Idea: manual and automated testing

### What it is

In manual testing a person clicks through the app. In automated testing a program does the clicks
and the checks, and a person reads the result.

### Why we need it

A person gets tired and bored doing the same 200 checks before every release. A program runs them
in minutes, the same way every time, even at 3 AM.

### Cricket comparison

Ball-tracking follows every ball the same way, every time, all day. A commentator's eye is better
at noticing something new and odd. Teams use both, and so do testers: automation for the repeated
checks, people for exploring.

### In this repository

This whole repository is automated tests. The [cricket worked example](worked-example-cricket.md)
shows the same checks done by hand first, in a table, and then by a test.

### Common mistake

Automating everything. Automate the checks that repeat and matter. Explore the rest by hand.

## Idea: Selenium WebDriver

### What it is

Selenium WebDriver is a free tool that lets a program control a web browser: open a page, click,
type and read what the page shows.

### Why we need it

Without it, a program cannot use a website the way a person does. With it, your Java code can be
the person at the keyboard.

### Cricket comparison

A captain does not bowl every ball. The captain tells the bowler what to bowl and where the
fielders stand. Your test is the captain, Selenium passes the instructions on, and the browser is
the bowler who actually does it.

### In this repository

[`DriverFactory.java`](../../src/main/java/io/github/logeshlodi/lambdatest/driver/DriverFactory.java)
starts the browser. Selenium Manager, which comes inside Selenium, finds or downloads the right
browser driver for you.

### Common mistake

Forgetting to close the browser. Every test must end with `driver.quit()`, or old browsers pile up
and slow the computer down. Here [`BaseTest`](../../src/test/java/io/github/logeshlodi/lambdatest/support/BaseTest.java)
does it in an `@AfterMethod(alwaysRun = true)`, so it happens even when a test fails.

## Idea: a cloud grid (LambdaTest)

### What it is

A cloud grid is a company that keeps thousands of real browsers on many operating systems. Your
test asks for one over the internet, for example "Safari on macOS", uses it, and gives it back.
LambdaTest (now called TestMu AI) is the cloud grid this repository was built for.

### Why we need it

Your laptop has one version of each browser and one operating system. Customers use many. A cloud
grid lets one test run on all of them, at the same time, without buying a single Mac.

### Cricket comparison

A touring team does not carry its own stadium. It plays at the ground that is booked for it, with
the pitch, lights and scoreboard ready. A cloud grid is that booked ground: you bring the team (your
tests), and the ground gives you the rest.

### In this repository

[`suites/certification.xml`](../../suites/certification.xml) asks for four browser and platform
pairs. On LambdaTest each one gets exactly that. On your laptop they all use your own browser.
You choose LambdaTest only by setting two environment variables, `LT_USERNAME` and `LT_ACCESS_KEY`.

### Common mistake

Typing the access key into the code. The first version of this repository did that and the key
became public. Keys go in environment variables or CI secrets, never in a file.

## Idea: a test, a check and a report

### What it is

A test is a small piece of code with three parts: **arrange** (open the page), **act** (click or
type) and **assert** (check the result). The report lists every test with a tick or a cross.

### Why we need it

Three clear parts make a test easy to read. A report lets anyone see in a minute what works and
what broke.

### Cricket comparison

A scorecard. Each ball is recorded the same way (bowler, batter, runs), so anyone can read the
match afterwards. A test report is the scorecard of a test run.

### In this repository

Run the checks that need no browser:

```bash
./mvnw test -Dsuite=suites/offline.xml
```

Then open `target/surefire-reports/index.html` to see every test with its result.

### Common mistake

A test with no assert. It clicks and types but checks nothing, so it passes even when the page is
broken. Every test needs at least one `assertThat(...)`.

## Idea: Java, Maven and TestNG

### What it is

- **Java** is the programming language the tests are written in.
- **Maven** builds the project: it downloads the libraries and runs the tests. `./mvnw` is a small
  script that downloads the right Maven for you.
- **TestNG** is the test framework: it finds methods marked `@Test`, runs them in the order and
  groups a **suite file** says, and writes the report.

### Why we need it

Selenium only controls the browser. You still need a language to write steps in, a tool to build
and run them, and a framework to say which code is a test and whether it passed.

### Cricket comparison

Selenium is the bat. Java is the player's skill, Maven is the kit bag that brings everything to the
ground, and TestNG is the match referee with the team sheet: it says who plays, in what order, and
records the result.

### In this repository

[`pom.xml`](../../pom.xml) lists every library and its version. The suite files in
[`suites/`](../../suites) are TestNG's team sheets: `./mvnw test -Dsuite=suites/cricket.xml` runs one.

### Common mistake

Installing Maven by hand and getting a different version. Use `./mvnw` (`mvnw.cmd` on Windows):
everyone then builds with the same Maven.

## Try it yourself

1. Run `./mvnw test -Dsuite=suites/offline.xml` and count how many tests ran.
2. Open [`cricket-scoreboard.html`](../../src/test/resources/practice-site/cricket-scoreboard.html)
   in your browser. Find the score. Now find the same score in `CricketScoreboardTest.java`.
3. In `src/test/resources/data/cricket-batters.csv`, change Arjun Mehta's strike rate from `85.2`
   to `85.3`. Run `./mvnw test -Dtest=StrikeRateTest` and read the failure. Put it back afterwards.

## Quiz

1. What are the three parts of a test?
   <details><summary>Answer</summary>Arrange (set up and open the page), act (click or type), assert (check the result).</details>
2. What decides whether a test runs on your laptop or on LambdaTest?
   <details><summary>Answer</summary>The settings, not the test: the <code>LT_USERNAME</code> and <code>LT_ACCESS_KEY</code> environment variables. Without them, the browser runs on your computer.</details>
3. Why use `./mvnw` and not your own Maven?
   <details><summary>Answer</summary>The wrapper downloads the Maven version the project was built with, so everyone gets the same build.</details>
4. Does "all tests passed" mean the software has no bugs?
   <details><summary>Answer</summary>No. It means the things the tests check work. Bugs can hide where no test looks.</details>

## Summary

- Testing compares what happens with what should happen.
- Automation repeats checks quickly and the same way every time.
- Selenium lets Java code control a real browser, on your computer or in a cloud grid.
- Keys for the cloud live in environment variables, never in code.
- A test arranges, acts and asserts; `./mvnw` builds and runs everything.

## Next

[Worked example: the live cricket scoreboard](worked-example-cricket.md), then
[Chapter 1: setup and settings](01-setup-and-settings.md).
