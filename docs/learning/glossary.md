# Glossary

Every word the chapters use that a beginner may not know, in plain English. Cricket comparisons where
they help.

| Word | What it means |
| --- | --- |
| **Actions** | Selenium's class for mouse and keyboard moves: drag, hover, right click, hold a key. |
| **Alert** | A pop-up box from the browser (OK, or OK and Cancel). The page waits until someone answers it. |
| **Arrange, act, assert** | The three parts of a test: set things up, do the action, check the result. |
| **Artifact** | A file a CI run keeps for download afterwards, such as the reports and failure screenshots. |
| **Assertion** | The line that checks a result, such as `assertThat(score).isEqualTo("CHE 182/3")`. If it is wrong, the test fails. |
| **AssertJ** | The library that gives the readable `assertThat(...)` checks used here. |
| **Automated testing** | A program does the clicks and checks, and a person reads the result. |
| **Bot check** | A "prove you are human" page some live sites show to browsers on CI machines. The tests skip with a reason; they never work around it. |
| **Browser driver** | A small program (chromedriver, geckodriver, msedgedriver) that takes Selenium's commands and controls one browser. |
| **Builder** | A way to make test data step by step: `ContactDetails.valid().zip(null).build()` is a valid form with one field changed. |
| **Capabilities** | The wish list sent when asking for a remote browser: browser, version, platform, and cloud settings. |
| **CI (continuous integration)** | A server that builds and tests the code on every change. Here it is GitHub Actions. |
| **Cloud grid** | A company that keeps many real browsers on many operating systems for your tests to use over the internet. LambdaTest is one. |
| **Container** | A small ready-made computer that runs inside yours, started by Docker. The Grid's hub and nodes are containers. |
| **CSS selector** | A short way to find elements by tag, id, class or attribute: `#score`, `[data-testid='need']`. |
| **CSV file** | A text file of rows, with values separated by commas. `cricket-batters.csv` is one. |
| **Data provider** | A TestNG method marked `@DataProvider` that returns rows; the test runs once per row. |
| **Data-driven test** | One test method run with many rows of data, like one bowling plan tried on every batter. |
| **`data-testid`** | An attribute added to HTML only so tests can find the element. It does not change when the page is restyled. |
| **Docker** | A tool that runs containers. `docker compose up -d` starts the Grid from `docker-compose.yml`. |
| **Environment variable** | A named value set in your shell, outside any file, such as `LT_USERNAME`. Programs can read it; it is never committed. |
| **Execution target** | Where the browser runs: `LOCAL`, `GRID` or `LAMBDATEST`. The settings choose it, never the test. |
| **Explicit wait** | `WebDriverWait`: checks a condition again and again until it is true or the time runs out. |
| **Factory pattern** | One class makes objects for everyone else. `DriverFactory` makes every browser, so tests never decide how. |
| **Flaky test** | A test that passes and fails with no code change, usually because it did not wait for the page. |
| **Fluent API** | Methods that return the object, so calls chain: `openSimpleForm().enterMessage("Hi").show()`. |
| **Fluent wait** | An explicit wait where you also choose how often to check and which errors to ignore. |
| **Frame (iframe)** | A page inside a page. Selenium must `switchTo().frame(...)` before it can see inside. |
| **Groups** | Labels on tests, such as `smoke`, so you can run only some of them with `-Dgroups=smoke`. |
| **Hard assertion** | A check that stops the test at the first failure, like the umpire giving a batter out. |
| **Headless** | A browser with no window on the screen. CI runs headless; `-Dheadless=true` does it on your laptop. |
| **Hub** | The part of a Selenium Grid that receives browser requests and hands each one to a node. |
| **LambdaTest (TestMu AI)** | The cloud grid this repository was built for. Its keys come only from `LT_USERNAME` and `LT_ACCESS_KEY`. |
| **Listener** | Code TestNG runs around every test without the test knowing, such as `CloudStatusListener`. |
| **Locator** | The address of an element on the page: by id, name, CSS selector, link text or XPath. |
| **`LT:Options`** | The map of LambdaTest's own settings inside the capabilities: keys, platform, build name, tunnel, recordings. |
| **Manual testing** | A person clicks through the app and compares what happens with what should happen. |
| **Maven** | The build tool: it downloads libraries and runs the tests. `./mvnw` is its wrapper. |
| **Maven wrapper (`mvnw`)** | A small script that downloads the right Maven version, so everyone builds the same way. |
| **Node** | A machine (or container) in a Grid that has browsers and runs the sessions the hub sends it. |
| **Page object** | One class per page that holds its locators and offers actions in plain words. Tests call it instead of using locators. |
| **PageFactory** | Selenium's older page-object style: fields marked `@FindBy`, filled by `PageFactory.initElements`. |
| **Parallel run** | Several tests at the same time, each with its own browser. `parallel="methods"` in a suite file. |
| **Playwright** | Another browser automation library. Its locators and checks wait by themselves. Lesson 6 uses it. |
| **Practice site** | The pages in `src/test/resources/practice-site`, served on this computer by `PracticeSite`, so tests need no public site. |
| **Property (DOM property)** | A value the page has now, read with `getDomProperty`, such as a field's `validationMessage`. |
| **Remote execution** | The test talks to a browser on another machine through `RemoteWebDriver`: on a Grid or in the cloud. |
| **Retry analyzer** | Tells TestNG to run a failed test again, up to a limit. Like a team's limited reviews. |
| **Secret** | Anything that lets someone use your account, such as an access key. Kept in environment variables and CI secrets only. |
| **Selenium Grid** | A hub and nodes that run browsers for tests on other machines. `docker-compose.yml` starts one. |
| **Selenium Manager** | The part of Selenium that finds or downloads the right browser driver for you. |
| **Selenium WebDriver** | The library that lets Java code control a real browser. |
| **Smoke test** | One of a few quick tests that show the build is alive before the rest run. |
| **Soft assertion** | A check that records a failure and carries on; `assertAll()` reports them all at the end. |
| **Strike rate** | Runs scored for every 100 balls faced, to one decimal place: 64 off 58 is 110.3. |
| **Suite file** | A TestNG XML file that lists which test classes run, with which parameters. The team sheet. |
| **Test case** | What to do and what should happen, written before the code. The worked example's step 0 table. |
| **TestNG** | The test framework: it finds `@Test` methods, runs them as a suite file says, and writes the report. |
| **`ThreadLocal`** | A box that holds one value per thread, so each test running at the same time has its own browser. |
| **Tunnel (LambdaTest Tunnel)** | A small program on your computer that lets a cloud browser open pages served on your computer. |
| **Validation message** | The browser's own message for a form field that is wrong, such as an empty required field. |
| **W3C WebDriver** | The standard every modern browser driver follows. It says where capabilities go. |
| **WebSocket** | A connection that stays open both ways. Playwright uses one to talk to a cloud browser. |
| **Workflow and job** | A GitHub Actions file (`ci.yml`) and the separate tasks in it, such as "Offline checks" or "Grid". |
| **XPath** | A way to find elements by walking the page's structure, for example "the input just before this output". |
