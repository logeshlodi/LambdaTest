# Chapter 1: setup and settings (roadmap steps 1 to 4)

## About this chapter

- **Read time:** 25 minutes
- **Level:** Beginner
- **You need first:** [Chapter 0](00-start-from-zero.md) and the [worked example](worked-example-cricket.md)
- **By the end you can:** run any suite, change a setting without touching code, and explain how the
  framework decides where the browser runs

## The big picture

```mermaid
flowchart LR
  M["./mvnw test -Dsuite=..."] --> S[Suite file<br/>step 1]
  S --> T[Test]
  T --> F[DriverFactory]
  C[config.properties and -D<br/>step 2: settings] --> F
  E[LT_USERNAME and LT_ACCESS_KEY<br/>step 2: secrets] --> F
  F --> Q{ExecutionTarget<br/>step 3}
  Q -->|LOCAL| L[Browser on this computer]
  Q -->|GRID| G[Selenium Grid]
  Q -->|LAMBDATEST| LT["Cloud browser with LT:Options<br/>step 4"]
```

## Idea: the Maven build and suite files (step 1)

### What it is

Maven reads [`pom.xml`](../../pom.xml), downloads the libraries and runs the tests. A **suite file**
is an XML list that tells TestNG which test classes to run, with which settings.

### Why we need it

Without a build tool, every person would download Selenium and TestNG by hand, and each laptop would
end up with different versions. Without suite files, you could not say "run only the checks that need
no browser".

### Cricket comparison

The suite file is the team sheet handed to the match referee before the toss. It names who plays
today and in what order. Maven is the team bus: it brings the players and the kit to the ground.

### In this repository

- [`suites/offline.xml`](../../suites/offline.xml): the checks that need no browser.
- [`suites/certification.xml`](../../suites/certification.xml): the default, the original assignment on
  four browser and platform pairs.
- [`suites/cricket.xml`](../../suites/cricket.xml): the worked example.
- `pom.xml` sets `<suite>suites/certification.xml</suite>`, so `-Dsuite=` picks another one:
  `./mvnw test -Dsuite=suites/offline.xml`.

### Common mistake

Running `mvn` from your own Maven install and getting a different version. Always use `./mvnw`
(`mvnw.cmd` on Windows). On a JDK 21, add `-Djava.release=21`.

## Idea: settings you can change from the command line (step 2)

### What it is

[`FrameworkConfig`](../../src/main/java/io/github/logeshlodi/lambdatest/config/FrameworkConfig.java)
reads every setting. It looks first at `-Dkey=value` on the command line, then at
[`config.properties`](../../src/main/resources/config.properties), then at a default in the code.

### Why we need it

The same test should run on Chrome today and on Firefox tomorrow, visible on your laptop and headless
in CI. If those choices lived inside the test, you would edit code for every run.

### Cricket comparison

The pitch report. The team (the test) stays the same, but the captain changes the plan for a green
pitch or a dry one. `-Dlocal.browser=firefox` is the captain reading the pitch report before the match.

### In this repository

```bash
./mvnw test -Dsuite=suites/cricket.xml -Dlocal.browser=firefox -Dheadless=true
./mvnw test -Dsuite=suites/cricket.xml -Dwait.seconds=5
```

[`FrameworkConfigTest`](../../src/test/java/io/github/logeshlodi/lambdatest/offline/FrameworkConfigTest.java)
checks the order: a `-D` value wins over the file.

### Common mistake

Changing `config.properties` for a one-off run and committing it by accident. Use `-D` for one run,
and change the file only when the default itself should change.

## Idea: secrets stay out of the code (step 2)

### What it is

A **secret** is anything that lets someone use your account, such as the LambdaTest access key.
[`LambdaTestCredentials`](../../src/main/java/io/github/logeshlodi/lambdatest/config/LambdaTestCredentials.java)
reads the user name and key only from the environment variables `LT_USERNAME` and `LT_ACCESS_KEY`.

### Why we need it

Code is copied, shared and pushed to GitHub. A key written in a file is public the moment the file is.
The first version of this repository had that exact problem.

### Cricket comparison

The team's dressing-room key is kept by the manager, not painted on the door. Anyone can read the
door; only the person who needs the key carries it.

### In this repository

- `LambdaTestCredentials.toString()` prints `accessKey=****`, so a log line never shows the key.
- [`LambdaTestCredentialsTest`](../../src/test/java/io/github/logeshlodi/lambdatest/offline/LambdaTestCredentialsTest.java)
  checks that blank variables count as "no keys".
- In CI the keys come from repository secrets, and the LambdaTest job stops politely when they are missing.

### Common mistake

Pasting the key into a `-D` option in a script you share, or into a screenshot of your terminal.
Set it once as an environment variable in your own shell and never print it.

## Idea: where the browser runs (step 3)

### What it is

[`ExecutionTarget`](../../src/main/java/io/github/logeshlodi/lambdatest/driver/ExecutionTarget.java)
has three values: `LOCAL`, `GRID` and `LAMBDATEST`. Its `resolve` method picks one: LambdaTest when both
keys are set, a Grid when `grid.url` is set, otherwise a local browser. `-Dtarget=` forces one.
[`DriverFactory.start`](../../src/main/java/io/github/logeshlodi/lambdatest/driver/DriverFactory.java)
then starts that kind of browser. This is the **factory pattern**: the test asks for a browser and never
decides how it is made.

### Why we need it

One test can then run on your laptop, on a Grid and in the cloud with no code change at all. That is the
main lesson of this repository.

### Cricket comparison

The same eleven players can play at Chepauk, at Wankhede or at Lord's. The ground changes; the team
sheet does not. `ExecutionTarget` is the fixture list that says which ground today's match is at.

### In this repository

[`ExecutionTargetTest`](../../src/test/java/io/github/logeshlodi/lambdatest/offline/ExecutionTargetTest.java)
tries every combination with no browser. Run it with `./mvnw test -Dsuite=suites/offline.xml`.

### Common mistake

Writing `new ChromeDriver()` inside a test. That test can then never run on a Grid or in the cloud.
Always get the browser from `driver()` in [`BaseTest`](../../src/test/java/io/github/logeshlodi/lambdatest/support/BaseTest.java).

## Idea: W3C capabilities and `LT:Options` (step 4)

### What it is

**Capabilities** are the wish list you send when you ask for a remote browser: browser name, version,
platform. The W3C standard says the browser name and version go at the top level, and every
vendor-specific wish goes in one map with a prefix. For LambdaTest that map is `LT:Options`.

### Why we need it

The cloud has thousands of browsers. Capabilities tell it exactly which one you want, and which
recordings (video, network log, console) to keep for the dashboard.

### Cricket comparison

A net session booking: "a turf pitch, a left-arm seamer, a bowling machine set to 130 kilometres an hour".
The first part is the same at every academy; the last part is special to one academy. `LT:Options` is
that special part.

### In this repository

[`LambdaTestOptionsFactory.build`](../../src/main/java/io/github/logeshlodi/lambdatest/driver/LambdaTestOptionsFactory.java)
builds the map. [`CapabilitiesTest`](../../src/test/java/io/github/logeshlodi/lambdatest/offline/CapabilitiesTest.java)
checks it with no cloud account, so you can learn this step for free.

### Common mistake

Putting LambdaTest settings at the top level of the capabilities, as old Selenium 3 examples do.
Selenium 4 speaks only W3C, and the grid ignores or refuses them there.

## Try it yourself

1. Run `./mvnw test -Dsuite=suites/offline.xml` and count the tests in the report.
2. Run `./mvnw test -Dsuite=suites/cricket.xml -Dtarget=lambdatest` with no keys set. Read the message:
   it tells you exactly which variables are missing.
3. In `ExecutionTargetTest`, find the `automaticChoices` row with both keys and a Grid URL. Which target
   wins, and what does the comment above it say about why?

## Quiz

1. How does `-Dsuite=suites/cricket.xml` change what runs?
   <details><summary>Answer</summary>It replaces the default suite in <code>pom.xml</code>, so TestNG runs the classes listed in <code>suites/cricket.xml</code>.</details>
2. A setting is in `config.properties` and also given as `-D`. Which value is used?
   <details><summary>Answer</summary>The <code>-D</code> value. <code>FrameworkConfig.get</code> looks at system properties first.</details>
3. Where do the LambdaTest keys come from, and why not from a file?
   <details><summary>Answer</summary>From the environment variables <code>LT_USERNAME</code> and <code>LT_ACCESS_KEY</code>. A file gets committed and shared, and then the key is public.</details>
4. With no keys and no `grid.url`, where does the browser run?
   <details><summary>Answer</summary>On this computer: <code>ExecutionTarget.LOCAL</code>.</details>
5. What goes inside `LT:Options`?
   <details><summary>Answer</summary>LambdaTest's own settings: user name, access key, platform, build and test name, tunnel, and which recordings to keep. Browser name and version stay at the top level.</details>

## Summary

- `./mvnw test -Dsuite=...` runs one suite; the wrapper gives everyone the same Maven.
- `-D` beats `config.properties`, which beats the code's default.
- Keys live only in environment variables and CI secrets.
- `ExecutionTarget` picks local, Grid or LambdaTest; the test never knows.
- Cloud wishes go in `LT:Options`, the W3C way.

## Next

[Chapter 2: first test and page objects](02-first-test-and-page-objects.md). Interview questions for
this chapter are in [interview prep section 5](../interview-prep.md#5-cloud-grids-lambdatest--testmu-ai).
