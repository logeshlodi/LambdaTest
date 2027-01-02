# Worked example: the live cricket scoreboard

Your first real test, one step at a time, on a page you already know how to read: a live cricket score.
About 30 minutes. The teams and players are made up. The last step runs the same test on a Selenium Grid
and on the LambdaTest cloud, which is what this repository is about.

- **Page:** [`src/test/resources/practice-site/cricket-scoreboard.html`](../../src/test/resources/practice-site/cricket-scoreboard.html)
- **Test data:** [`src/test/resources/data/cricket-batters.csv`](../../src/test/resources/data/cricket-batters.csv)
- **Page object:** [`pages/ScoreboardPage.java`](../../src/main/java/io/github/logeshlodi/lambdatest/pages/ScoreboardPage.java)
- **Tests:** [`lesson00_cricket_worked_example`](../../src/test/java/io/github/logeshlodi/lambdatest/lesson00_cricket_worked_example)
- **Suite:** [`suites/cricket.xml`](../../suites/cricket.xml): 18 tests, 8 with no browser and 10 in a browser
- **Run it all:** `./mvnw test -Dsuite=suites/cricket.xml`

## The match

Chennai Chargers are chasing 251 against Mumbai Mavericks in the 3rd ODI. After 32 overs they are 182 for 3.
Rohan Iyer (64 off 58 balls) and Kabir Nair (31 off 37) are batting. Sanjay Pillai is about to bowl over 33.
Each press of **Bowl next ball** plays the next ball of that over: 4, 1, 0, 6, 2, 1.

```mermaid
sequenceDiagram
  participant T as Test (CricketScoreboardTest)
  participant P as Page object (ScoreboardPage)
  participant B as Browser (local, Grid or LambdaTest)
  participant S as Scoreboard page
  T->>P: bowlNextBall()
  P->>B: click "Bowl next ball"
  B->>S: click event
  Note over S: 0.8 seconds: "Ball in progress..."
  S-->>B: score 186/3, overs 32.1, commentary "FOUR"
  P->>B: wait until the overs change
  B-->>P: "(32.1 ov)"
  T->>P: score()
  P-->>T: "CHE 186/3"
  T->>T: assertThat(score).isEqualTo("CHE 186/3")
```

## Step 0: test it by hand first

Open the page in a browser (double-click the file). Write down what you expect before you click:

| You do | You expect |
| --- | --- |
| Nothing | `CHE 182/3`, `(32.0 ov)`, `Need 69 runs from 108 balls`, Rohan Iyer on strike |
| Press **Bowl next ball** once | A FOUR: `CHE 186/3`, `(32.1 ov)`, Iyer 68 with 8 fours, strike rate 115.3 |
| Press it twice more | A single (the batters swap ends), then no run to Nair: `CHE 187/3` |
| Press it three more times | A six, 2 runs and a single: `CHE 196/3`, `(33.0 ov)`, the button is disabled |
| Choose Mumbai Mavericks | Their five players, with Sanjay Pillai and without Rohan Iyer |

This table is a set of **test cases**: what to do and what should happen. The rest of this page turns each
row into code.

## Step 1: test the arithmetic without a browser

A strike rate is runs for every 100 balls: 64 off 58 is `64 x 100 / 58 = 110.3`. That is a rule, not
something only a browser can show, so it gets a plain Java test that runs in milliseconds.

[`StrikeRate.java`](../../src/test/java/io/github/logeshlodi/lambdatest/lesson00_cricket_worked_example/StrikeRate.java):

```java
return BigDecimal.valueOf(runs * 100L).divide(BigDecimal.valueOf(balls), 1, RoundingMode.HALF_UP);
```

TestNG has no built-in CSV reader, so
[`CricketData.java`](../../src/test/java/io/github/logeshlodi/lambdatest/lesson00_cricket_worked_example/CricketData.java)
reads the file and hands each line to the test as a `Batter` record through a `@DataProvider`.
[`StrikeRateTest.java`](../../src/test/java/io/github/logeshlodi/lambdatest/lesson00_cricket_worked_example/StrikeRateTest.java)
checks all five batters, plus three edge cases a scorer knows: 0 off 0 balls, two sixes off six balls, and
negative runs, which must be refused.

```java
@Test(dataProvider = "batters", dataProviderClass = CricketData.class)
public void matchesTheScorecard(Batter batter) {
    assertThat(StrikeRate.of(batter.runs(), batter.balls())).as(batter.name()).hasToString(batter.strikeRate());
}
```

Run it with no browser at all: `./mvnw test -Dtest=StrikeRateTest`. CI runs it in the offline job.

**Why first:** the fastest, most stable tests check the rules. Keep the browser for what only a browser can show.

## Step 2: find things on the page (locators)

A **locator** tells Selenium how to find an element. The score has a `data-testid` attribute that exists only
for tests, so it does not change when someone restyles the page:

```java
private static final By SCORE = By.cssSelector("[data-testid='score']");
```

The test reads it and checks it:

```java
assertThat(scoreboard.score()).isEqualTo("CHE 182/3");
```

## Step 3: wait for the next ball (explicit waits)

After the click, the page takes 0.8 seconds to show the ball, like a real score app waiting for the next
update. If the test reads the score at once, it reads the old one and fails. So the page object waits until
the overs change and the "Ball in progress" line has gone:

```java
clickable(BOWL).click();
wait.until(ExpectedConditions.not(ExpectedConditions.textToBe(OVERS, oversBefore)));
wait.until(ExpectedConditions.invisibilityOfElementLocated(BALL_IN_PROGRESS));
```

The wait checks again and again and moves on the moment the page is ready. Never use `Thread.sleep(1000)`:
it always waits the full second, and fails when the page is slower than that. On a cloud browser far away,
it would be slower.

Cricket rules inside the tests:

- An odd number of runs swaps the batters' ends. After a FOUR and a single, the third ball is bowled to Nair,
  not Iyer. `singleSwapsStrike` checks that.
- The end of an over swaps ends too. Nair takes a single off the sixth ball (swap), then the over ends (swap
  again), so Nair faces the next over. `endOfOverSwapsStrike` checks that, and that the button is disabled.

## Step 4: read the batting card by column name (tables and test data)

The batting card is an HTML table. `battingCell("Rohan Iyer", "R")` finds the row whose first cell is the
batter's name, and the column whose heading is `R`. If someone adds a column, the test still works, because it
never counts to "the third cell".

The same CSV file as step 1 feeds the browser test, so one file holds the expected scorecard:

```csv
batter,runs,balls,strikeRate
Rohan Iyer,64,58,110.3
```

`battingCardMatchesTheData` runs once per row. This is **data-driven testing**: one test method, many rows of
data, one report line per row.

## Step 5: choose from a drop-down

```java
new Select(visible(TEAM)).selectByVisibleText(team);
```

`Select` works with a real HTML `<select>`. `showsTheOtherSquad` then checks that the Mumbai Mavericks list has
five players, includes Sanjay Pillai and does not include Rohan Iyer.

## Step 6: hide the locators in a page object

All the locators live in one class,
[`ScoreboardPage.java`](../../src/main/java/io/github/logeshlodi/lambdatest/pages/ScoreboardPage.java), next to
the other page objects, and it extends `BasePage` for its wait. The test speaks cricket, not HTML:

```java
scoreboard.bowl(3);
assertThat(scoreboard.score()).isEqualTo("CHE 187/3");
```

If the page's HTML changes, one class changes, not every test. That is the **page object** pattern.

## Step 7: the same test on a Grid and in the cloud

[`CricketScoreboardTest`](../../src/test/java/io/github/logeshlodi/lambdatest/lesson00_cricket_worked_example/CricketScoreboardTest.java)
extends `BaseTest`, so it never starts a browser itself. The settings decide where the browser runs:

| Command | Where the browser runs |
| --- | --- |
| `./mvnw test -Dsuite=suites/cricket.xml` | On this computer (Chrome, visible) |
| `./mvnw test -Dsuite=suites/cricket.xml -Dheadless=true -Dlocal.browser=firefox` | On this computer, Firefox, no window |
| `./mvnw test -Dsuite=suites/cricket.xml -Dgrid.url=http://localhost:4444` | On the Docker Grid (`docker compose up -d` first) |
| `LT_USERNAME` and `LT_ACCESS_KEY` set, the tunnel running, `-Dlt.tunnel=true` | On a LambdaTest browser, through the tunnel |

Without the tunnel, a cloud browser cannot open a page on your computer. So on LambdaTest without
`-Dlt.tunnel=true` the browser tests are skipped with a clear reason, before any cloud minutes are used. CI
has no LambdaTest keys in pull requests, so it runs the worked example locally and on the Grid.

## Break it on purpose

Each change below makes tests fail. Make it, run `./mvnw test -Dsuite=suites/cricket.xml`, read the failure,
then put it back.

1. In the CSV file, change Rohan Iyer's strike rate from `110.3` to `110.4`. The strike-rate row and the
   batting-card row for Iyer both fail: one file feeds both.
2. In `ScoreboardPage.bowlNextBall()`, delete the two `wait.until` lines. The tests that bowl can read the score
   before the last ball is shown, and fail.
3. In the page's script, change the first ball of the over from `4` to `6`. Every test that bowls fails;
   `nextBallIsAFour` finds `CHE 188/3` instead of `CHE 186/3`.

## What you used, and where it is taught

| Step | Idea | Chapter |
| --- | --- | --- |
| 1 | A test without a browser, test data from a file | [Chapter 3](03-waits-checks-and-data.md) |
| 2 | Locators | [Chapter 2](02-first-test-and-page-objects.md) |
| 3 | Explicit waits | [Chapter 3](03-waits-checks-and-data.md) |
| 4 | Tables, data-driven tests | [Chapter 2](02-first-test-and-page-objects.md), [Chapter 3](03-waits-checks-and-data.md) |
| 5 | Drop-downs | [Chapter 2](02-first-test-and-page-objects.md) |
| 6 | Page objects | [Chapter 2](02-first-test-and-page-objects.md) |
| 7 | Where the browser runs, Grid, cloud and tunnel | [Chapter 1](01-setup-and-settings.md), [Chapter 5](05-grid-cloud-and-ci.md) |
