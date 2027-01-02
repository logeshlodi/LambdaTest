# Learning order

New here? Read [Start here](start-here.md) first: it tells you which steps to take and which to skip.

Every step has four parts, the same in each of these learning repositories:

- **Read:** the chapter or the test to read.
- **Run:** the command that shows it working. On Windows use `mvnw.cmd` instead of `./mvnw`. On a JDK 21
  add `-Djava.release=21`.
- **Try:** a small change to make, then watch what happens.
- **Check:** questions to answer from memory, in the chapter's quiz and in [interview-prep.md](../interview-prep.md).

Words you do not know are in the [glossary](glossary.md). Commands you type often are in the
[cheat sheet](../cheat-sheet.md). How the parts fit together is in [architecture](../architecture.md).
The full step list with every class is in the [learning roadmap](../learning-roadmap.md).

```mermaid
flowchart LR
  S0[0. Start from zero] --> WE[Worked example:<br/>cricket scoreboard]
  WE --> S1[1. Setup and settings<br/>roadmap steps 1-4]
  S1 --> S2[2. First test and page objects<br/>steps 5-7b, lesson 7]
  S2 --> S3[3. Waits, checks and data<br/>steps 8-11]
  S3 --> S4[4. Many tests at once<br/>steps 12-15, 19]
  S4 --> S5[5. Grid, cloud and CI<br/>steps 16-18b, 20]
  S5 --> I[Interview prep]
```

Every suite is one command: `./mvnw test -Dsuite=suites/NAME.xml`. One class is `./mvnw test -Dtest=ClassName`.

| Step | Read | Run | Try | Check |
| --- | --- | --- | --- | --- |
| 0 | [Start from zero](00-start-from-zero.md) | `./mvnw test -Dsuite=suites/offline.xml` | Change `85.2` to `85.3` in `cricket-batters.csv`, run `./mvnw test -Dtest=StrikeRateTest` and read the failure | [Quiz](00-start-from-zero.md#quiz) |
| WE | [Worked example: cricket scoreboard](worked-example-cricket.md) | `./mvnw test -Dsuite=suites/cricket.xml` | The three "break it on purpose" changes | Explain each step to a friend |
| 1 | [Setup and settings](01-setup-and-settings.md): Maven, suites, settings, secrets, where the browser runs | `./mvnw test -Dsuite=suites/offline.xml` | Run `./mvnw test -Dsuite=suites/cricket.xml -Dtarget=lambdatest` with no keys and read the message | [Quiz](01-setup-and-settings.md#quiz), [interview section 5](../interview-prep.md#5-cloud-grids-lambdatest--testmu-ai) |
| 2 | [First test and page objects](02-first-test-and-page-objects.md): the script, locators, the slider, page objects, PageFactory, every control | `./mvnw test -Dheadless=false` | Rewrite a locator in `SimpleFormPage` as a CSS selector | [Quiz](02-first-test-and-page-objects.md#quiz), [interview sections 1 and 4](../interview-prep.md#1-selenium-webdriver-basics) |
| 3 | [Waits, checks and data](03-waits-checks-and-data.md): waits, soft assertions, form checks, data providers, groups | `./mvnw test -Dsuite=suites/lessons.xml -Dgroups=smoke` | Add a row to the `invalidForms` data provider | [Quiz](03-waits-checks-and-data.md#quiz), [interview sections 2 and 3](../interview-prep.md#2-waits) |
| 4 | [Many tests at once](04-many-tests-at-once.md): listeners, retries, parallel runs, cross-browser, the local site | `./mvnw test -Dsuite=suites/lessons.xml -Dlocal.browser=firefox` | Set `thread-count="6"` in `suites/lessons.xml` and time the run | [Quiz](04-many-tests-at-once.md#quiz) |
| 5 | [Grid, cloud and CI](05-grid-cloud-and-ci.md): Docker Grid, LambdaTest, the tunnel, Playwright, GitHub Actions | `docker compose up -d`, then `./mvnw test -Dsuite=suites/cricket.xml -Dgrid.url=http://localhost:4444` | Run `./mvnw test -Dsuite=suites/playwright.xml` and compare it with lesson 1 | [Quiz](05-grid-cloud-and-ci.md#quiz), [interview section 6](../interview-prep.md#6-selenium-grid) |
| Next | [Framework design](../framework-design.md), [modernization report](../modernization-report.md) | `./mvnw test -Dsuite=suites/controls.xml -Dcontrols.site=local` | Pick one lesson 7 control and write a page object for it | [Interview prep](../interview-prep.md) |

At about an hour a day, steps 0 to 2 take a week, and the rest another week.

## How to use a step

1. Read the chapter once, quickly. Then open the test it names and read it slowly: the Javadoc
   explains why, not just what.
2. Run the command with `-Dheadless=false` (the default here) and watch the browser.
3. Make the "Try" change and predict what will happen before you run it.
4. Answer the quiz out loud before you open the answers.
5. Break something on purpose and fix it. A test you have broken is a test you understand.

Each chapter follows the same [chapter template](chapter-template.md).
