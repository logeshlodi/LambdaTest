# Chapter 3: waits, checks and data (roadmap steps 8 to 11)

## About this chapter

- **Read time:** 25 minutes
- **Level:** Beginner to intermediate
- **You need first:** [Chapter 2](02-first-test-and-page-objects.md)
- **By the end you can:** wait for a slow page without `Thread.sleep`, report every failed check at once,
  read the browser's own form messages, and run one test with many rows of data

## The big picture

```mermaid
flowchart LR
  A[Action: click or type] --> W{Ready yet?<br/>step 8: waits}
  W -->|not yet, check again| W
  W -->|yes| C[Check the result]
  C --> H[Hard assert: stop at the first failure]
  C --> S[Soft assert: collect them all<br/>step 8]
  C --> V[Browser form check<br/>step 9]
  D[Data provider rows<br/>step 10] --> A
  G[Groups such as smoke<br/>step 11] --> R[Which tests run]
```

## Idea: explicit and fluent waits (step 8)

### What it is

A **wait** pauses the test until something is true: an element is visible, a button is clickable, a text
has changed. An **explicit wait** (`WebDriverWait`) checks a condition again and again until it is true or
the time runs out. A **fluent wait** is an explicit wait where you also choose how often to check and which
errors to ignore.

### Why we need it

Pages load data in the background. A test that reads too early reads the old page and fails, even though
nothing is broken. That is the most common cause of **flaky tests**: tests that pass and fail with no code change.

### Cricket comparison

A fielder under a high catch watches the ball and closes the hands when it arrives. `Thread.sleep` is
closing the hands after two seconds, whatever the ball does. An explicit wait watches the ball.

### In this repository

- [`BasePage`](../../src/main/java/io/github/logeshlodi/lambdatest/pages/BasePage.java) has `visible(...)` and
  `clickable(...)`, both explicit waits with the timeout from `wait.seconds`.
- [`WaitsAndAssertionsTest.fluentWaitPollsForACondition`](../../src/test/java/io/github/logeshlodi/lambdatest/lesson03_waits_assertions/WaitsAndAssertionsTest.java)
  builds a `FluentWait` that checks every 200 milliseconds.
- The worked example's `ScoreboardPage.bowlNextBall()` waits until the overs change after each ball.

### Common mistake

Fixing a flaky test with `Thread.sleep(3000)`. Every run gets 3 seconds slower and still fails on a slow
day. Wait for the exact thing the test needs.

## Idea: hard and soft assertions (step 8)

### What it is

A **hard assertion** (`assertThat(...)`) stops the test at the first check that fails. A **soft assertion**
(`SoftAssertions`) writes down every failed check and reports them all at the end, with `assertAll()`.

### Why we need it

When a form has ten fields, you want to know all the fields that are wrong in one run, not one per run.

### Cricket comparison

A hard assertion is the umpire giving a batter out: the innings of that test ends there. A soft assertion is
the match referee's report: it notes every incident through the day and hands them all in after stumps.

### In this repository

`WaitsAndAssertionsTest.emptyFormIsBlockedWithAMessageForEveryField` checks ten fields softly, then calls
`softly.assertAll()`.

### Common mistake

Forgetting `assertAll()`. The soft assertions then record failures and nobody reads them, so the test passes.

## Idea: the browser's own form checks (step 9)

### What it is

HTML fields can say `required` or `type="email"`. The browser then refuses to submit a wrong form and keeps a
message for each wrong field in the field's `validationMessage` property.

### Why we need it

That message is never in the page's HTML, so you cannot find it with a locator. You have to ask the field.

### Cricket comparison

The third umpire's no-ball check. The bowler's foot is judged by the system, not by what anyone shouts. The
browser is that system for a form; `validationMessage` is its verdict.

### In this repository

[`InputFormPage.validationMessage(field)`](../../src/main/java/io/github/logeshlodi/lambdatest/pages/InputFormPage.java)
reads `getDomProperty("validationMessage")`. Lessons 3 and 4 use it.

### Common mistake

Checking the exact words of the message. Chrome, Firefox and Edge word it differently, and so does each
language. Check that it is not blank.

## Idea: data-driven tests and a builder (step 10)

### What it is

A TestNG **data provider** is a method marked `@DataProvider` that returns rows. TestNG runs the test once
per row. A **builder** makes test data step by step: start from a valid form and change one field.

### Why we need it

Four wrong forms would otherwise be four copies of the same test. With a data provider they are one test
and four rows, and the report shows each row by name.

### Cricket comparison

One bowling plan tried against every batter in the opposition line-up. The plan (the test) is the same; the
batter (the row) changes each time.

### In this repository

- [`InputFormDataDrivenTest`](../../src/test/java/io/github/logeshlodi/lambdatest/lesson04_data_driven/InputFormDataDrivenTest.java):
  the `invalidForms` rows, such as "email without @".
- [`ContactDetails.valid().email("test.user.example.com").build()`](../../src/main/java/io/github/logeshlodi/lambdatest/pages/ContactDetails.java):
  a valid form with one wrong field.
- The worked example reads its rows from a CSV file through
  [`CricketData`](../../src/test/java/io/github/logeshlodi/lambdatest/lesson00_cricket_worked_example/CricketData.java).

### Common mistake

Changing several fields in one row. When that row fails you do not know which field caused it. Change one
thing per row.

## Idea: groups (step 11)

### What it is

`@Test(groups = "smoke")` puts a test in a group. `-Dgroups=smoke` runs only that group.

### Why we need it

A quick set of the most important tests (a **smoke** set) tells you in a minute whether a build is worth
testing further.

### Cricket comparison

The toss and the first over. If the pitch is flooded, nobody plays the other 49 overs. Smoke tests are that
first look.

### In this repository

`./mvnw test -Dsuite=suites/lessons.xml -Dgroups=smoke`. The worked example's `showsTheScore` is in the
smoke group too.

### Common mistake

Putting most tests in the smoke group. Then it is no longer quick. Keep it to the few tests that show the
build is alive.

## Try it yourself

1. Add a row to `invalidForms`: `{ "missing city", ContactDetails.valid().city(null).build(), InputFormPage.CITY }`.
   Run `./mvnw test -Dsuite=suites/lessons.xml` and find the new line in the report.
2. In `WaitsAndAssertionsTest`, remove `softly.assertAll()` and make one check wrong. Does the test fail?
   Put it back.
3. Run `./mvnw test -Dsuite=suites/cricket.xml -Dgroups=smoke`. How many tests ran?

## Quiz

1. Why is `Thread.sleep` a bad wait?
   <details><summary>Answer</summary>It always waits the full time, even when the page is ready, and still fails when the page is slower than the guess.</details>
2. When would you use a soft assertion?
   <details><summary>Answer</summary>When one test checks many independent things, such as every field of a form, and you want all the failures in one run.</details>
3. Where is a field's validation message kept?
   <details><summary>Answer</summary>In the field's <code>validationMessage</code> property, read with <code>getDomProperty</code>. It is not in the HTML.</details>
4. What does `ContactDetails.valid().zip(null).build()` give you?
   <details><summary>Answer</summary>A valid form with the zip code left empty: exactly one thing wrong.</details>

## Summary

- Wait for a condition, never for a fixed time.
- Hard assertions stop; soft assertions collect and need `assertAll()`.
- Ask the field for its `validationMessage`; do not check the exact words.
- One test, many rows: `@DataProvider`, with one change per row.
- `groups = "smoke"` and `-Dgroups=smoke` give a quick first check.

## Next

[Chapter 4: many tests at once](04-many-tests-at-once.md). Interview questions are in
[interview prep section 2](../interview-prep.md#2-waits) and [section 3](../interview-prep.md#3-testng).
