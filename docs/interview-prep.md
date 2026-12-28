# Interview preparation

Questions grouped by topic, from beginner to advanced, with short answers that point to the code
in this repo. Read the answer, then find the line in the code that shows it.

## 1. Selenium WebDriver basics

**Beginner**
- *What is WebDriver?* A W3C standard API that drives a real browser through a driver
  (chromedriver, geckodriver, msedgedriver). Selenium is the most used implementation.
- *Which locators are there, and which do you prefer?* id, name, CSS selector, XPath, link text,
  partial link text, tag name, class name. Prefer id and name, then CSS. Text-based XPath breaks
  when wording changes: the live playground changed "Get Checked value" to "Get Checked Value",
  which broke the original test (see `SimpleFormPage`).
- *`findElement` versus `findElements`?* The first throws `NoSuchElementException` when nothing
  matches; the second returns an empty list (used in `InputFormPage.isSuccessShown`).

**Intermediate**
- *What is Selenium Manager?* Since Selenium 4.6 it finds or downloads the right driver and even
  the browser. WebDriverManager and `System.setProperty("webdriver.chrome.driver", ...)` are no
  longer needed, so this repo removed WebDriverManager.
- *`DesiredCapabilities` versus `ChromeOptions`?* Options classes are the Selenium 4 way: typed,
  per browser, W3C-compliant (`BrowserOptionsFactory`).

**Advanced**
- *Why are there two elements with id `user-message` on the live page, and what do you do?* Ids
  should be unique but real pages break the rule. Narrow the locator: `input#user-message`.

## 2. Waits

**Beginner**
- *Implicit versus explicit wait?* Implicit applies to every `findElement`; explicit waits for one
  condition. Use explicit waits (`BasePage.visible`, `clickable`).

**Intermediate**
- *Why not mix them?* An implicit wait inside an explicit wait's polling multiplies the time-outs
  and makes them unpredictable. The original test set `implicitlyWait(20s)` eight times.
- *What is a FluentWait?* An explicit wait with your own polling interval, ignored exceptions and
  message (`WaitsAndAssertionsTest.fluentWaitPollsForACondition`).

**Advanced**
- *How do you handle a slider whose drag result depends on the window width?* Drag close, then
  move with arrow keys until the value is exact (`SliderPage.moveTo`).

## 3. TestNG

**Beginner**
- *Order of annotations?* `@BeforeSuite`, `@BeforeTest`, `@BeforeClass`, `@BeforeMethod`, `@Test`,
  then the `@After...` ones in reverse.
- *What does `testng.xml` give you?* Suites, `<test>` blocks, parameters, groups, listeners and
  parallel settings, without changing code.

**Intermediate**
- *`@Parameters` versus `@DataProvider`?* Parameters come from the suite file, one value per
  `<test>` (browser, version, platform). Data providers feed many rows to one method (`t04`).
- *`parallel="tests"` versus `"methods"`?* `tests` runs `<test>` blocks side by side (suites/certification.xml);
  `methods` runs methods side by side, so shared state must be per thread (suites/lessons.xml and
  `DriverContext`).
- *Why is Surefire pinned to 3.5.x here?* From 3.6.0 Surefire runs TestNG through the JUnit Platform
  and ignores `suiteXmlFiles`.

**Advanced**
- *Listener types?* `ITestListener` (test events), `IInvokedMethodListener` (around every method,
  used here because it runs before `@AfterMethod` quits the browser), `ISuiteListener`,
  `IAnnotationTransformer` (for example to add a retry analyzer to every test), `IReporter`.
- *How does a retry analyzer report?* Failed attempts show as skipped (retried), the last attempt
  is the result (`RetryOnceAnalyzerTest`).

## 4. Page Object Model and design patterns

**Beginner**
- *What is a page object?* A class per page that holds its locators and offers its actions, so
  tests read like steps and a locator changes in one place.

**Intermediate**
- *What was wrong with the original page objects?* `static WebElement` fields and singletons: one
  instance for all tests, shared by parallel threads, stale after a reload.
- *`@FindBy` with PageFactory or `By` fields?* PageFactory proxies are lazy but hide when the lookup
  happens and need `initElements`. `By` fields with an explicit wait are clearer, which is what
  `BasePage` does. `pages/SimpleFormFactoryPage` shows the PageFactory way, done safely (instance
  fields, explicit waits), next to `SimpleFormPage` with `By` fields.

**Advanced**
- *Which patterns does this repo use?* Factory (`DriverFactory`), Builder (`ContactDetails`),
  fluent interface (page methods return the next page), template method (`BaseTest`), and
  `ThreadLocal` per-thread state (`DriverContext`). Singleton is avoided for drivers on purpose.

## 5. Cloud grids (LambdaTest / TestMu AI)

**Beginner**
- *Why use a cloud grid?* Many browser, version and OS pairs without owning machines; video, logs
  and screenshots for every session.
- *How do you connect?* `RemoteWebDriver` to the hub URL (`https://hub.lambdatest.com/wd/hub`) with
  options that carry `LT:Options`.

**Intermediate**
- *Where do the credentials go?* Environment variables (`LT_USERNAME`, `LT_ACCESS_KEY`) and CI
  secrets. Never in code: the first version of this repo had them in the test class, which made
  them public, and the key had to be regenerated.
- *How do you mark a session passed or failed on the dashboard?* Run the script
  `lambda-status=passed` or `failed` before quitting (`CloudStatusListener`).
- *What is the tunnel?* A program you run that lets cloud browsers open pages on your machine or a
  private network; turn it on with `tunnel: true` in `LT:Options`.

**Advanced**
- *Cloud costs minutes. How do you keep CI cheap?* Run every push on local headless browsers and a
  Docker Grid; run the cloud matrix weekly or before a release (`lambdatest-cloud` job).
- *A test passes locally and fails only on the cloud. What do you check?* The session video and
  console log, the browser version, time zone and screen size of the VM, network latency (explicit
  waits), and whether the page differs by region.

### Playwright on a cloud grid (lesson 6)

- *How does Playwright reach a cloud browser?* `BrowserType.connect(wss://...)`: one WebSocket, with the capabilities as URL-encoded JSON in the address. Selenium sends them in a "new session" HTTP request instead.
- *Where do the vendor settings go?* Under `LT:Options`, the same as Selenium; credentials come from `LT_USERNAME` and `LT_ACCESS_KEY`. The address holds the key, so never log it (`PlaywrightCloudEndpoint.toString()` hides it).
- *How do you mark the result on the dashboard?* With a `lambdatest_action` `setTestStatus` call through `page.evaluate`, the Playwright twin of `lambda-status` in Selenium.
- *Why fewer waits than in lesson 1?* Playwright locators and `assertThat` wait and retry by themselves until a timeout.

## 6. Selenium Grid

**Beginner**
- *What is Selenium Grid?* A hub that receives `RemoteWebDriver` sessions and sends each to a node
  with the right browser.

**Intermediate**
- *Standalone versus hub and nodes?* Standalone is one container with one browser; hub plus nodes
  scales and mixes browsers (`docker-compose.yml`).

**Advanced**
- *Why serve the practice pages over HTTP?* A browser in a container cannot open a `file://` path on
  your machine. On Docker Desktop also bind to `0.0.0.0` and use `host.docker.internal`.

## 7. Real enterprise scenarios

- *The demo site changed overnight and the nightly is red.* Keep a local copy of the pages for
  every-push CI, run the live site as a separate, non-blocking job, and fix locators to use ids.
- *The live site shows "Just a moment... verify you are human" to CI.* A bot check is the site's
  decision, not a test bug: do not try to defeat it. Detect it and skip with a clear reason
  (`LiveSiteCheck`), keep the every-push checks on pages you control, and test the live site where
  it is allowed (the vendor's own cloud, or an allow-listed test environment).
- *Parallel runs fail at random with "session not found".* A shared static driver: move it to a
  `ThreadLocal` or one driver per test instance.
- *An access key was pushed to GitHub.* Regenerate it at once in the provider's settings, move it
  to an environment variable or secret store, and decide whether to rewrite git history (the key
  is in old commits even after the file is fixed).
- *Edge fails on a fresh CI runner.* First-run pages and a slow first start: add
  `--no-first-run --no-default-browser-check` and start Edge once before the tests (`ci.yml`).

## 8. Common mistakes

- Catching every exception in a test and printing it: the test always passes. The original
  assignment did this.
- `Thread.sleep` instead of waits; global implicit waits.
- Locators on visible text that marketing can change.
- Real names, employers or passwords as test data.
- A static `WebDriver` with parallel tests.
- Committing `test-output/`, `target/` and IDE files.

## 9. Trade-offs and performance

- **Cloud versus own Grid:** the cloud has every browser and OS and nothing to maintain, but costs
  per minute and adds latency; an own Grid is fast and free per run but needs upkeep and covers
  fewer platforms.
- **One browser per test versus per class:** per test isolates failures; per class is faster.
- **Parallelism:** more threads finish sooner until CPU, memory or the grid's session limit is
  reached. Four to six local browsers is a typical limit on a laptop.
- **Retries:** make CI green through real noise, but can hide flaky tests. Track every retry.

## 10. Official documentation

- Selenium: https://www.selenium.dev/documentation/
- TestNG: https://testng.org/
- AssertJ: https://assertj.github.io/doc/
- LambdaTest (TestMu AI) Selenium with Java: https://www.testmuai.com/support/docs/java-with-selenium-running-java-automation-scripts-on-testmu-selenium-grid/
- Selenium Grid in Docker: https://github.com/SeleniumHQ/docker-selenium
