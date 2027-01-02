# Start here

This repository started as one certification test and grew into seven lessons, a local practice site
and a cloud grid. Nobody needs all of it on day one. Find the line that sounds like you, and follow it.

| You are | Start with | Then | Skip for now |
| --- | --- | --- | --- |
| A school or college student | [Start from zero](00-start-from-zero.md) | The [worked example](worked-example-cricket.md), then chapters 1 and 2 | The Grid, the tunnel, Playwright |
| A fresher in your first testing job | The [worked example](worked-example-cricket.md) | Chapters 1 to 4 | LambdaTest until chapter 4 works on your laptop |
| A manual tester moving to automation | [Start from zero](00-start-from-zero.md), the part on manual and automated testing | The worked example's "test it by hand first", then chapters 1 to 3 | Parallel runs and the cloud until chapter 3 works |
| An automation engineer | The [architecture](../architecture.md) and the [cheat sheet](../cheat-sheet.md) | Chapters 4 and 5, then [framework design](../framework-design.md) | Chapter 0 |
| Preparing for an interview | [Interview prep](../interview-prep.md) | Each chapter's quiz and "common mistake" | Nothing: read the mistakes in every chapter |

## What you need

- Java 21 or newer (the build uses 25) and a browser: Chrome, Firefox or Edge. See [Setup](../setup-and-troubleshooting.md).
- Nothing else for your laptop: `./mvnw` downloads Maven and the libraries, and Selenium Manager finds the browser driver.
- No internet for the tests themselves: every practice page is in `src/test/resources/practice-site`.
- No LambdaTest account until chapter 5. Without one, every test runs on your own browser.

## Your first ten minutes

```bash
git clone https://github.com/logeshlodi/learn-selenium-lambdatest-cloud.git
cd learn-selenium-lambdatest-cloud
./mvnw test -Dsuite=suites/offline.xml   # checks with no browser: a minute the first time
./mvnw test -Dsuite=suites/cricket.xml   # the cricket worked example: watch Chrome open
```

On Windows, use `mvnw.cmd` instead of `./mvnw`. On a JDK 21, add `-Djava.release=21` to every command.

Then go to the [learning order](README.md).

## Keep these open beside you

- The [glossary](glossary.md), for any word you do not know.
- The [cheat sheet](../cheat-sheet.md), for commands and code you type often.
