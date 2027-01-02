# Learning roadmap

Work through the lessons in order. Each one runs on its own, and each builds on the one before.
Run a lesson from the IDE (right-click, Run as TestNG test) or with Maven.

Brand new to testing? Do the [beginner kit](learning/start-here.md) first: [chapter 0](learning/00-start-from-zero.md)
and the [cricket scoreboard worked example](learning/worked-example-cricket.md) (`lesson00_cricket_worked_example`).
The steps below are grouped into five plain-English chapters in [docs/learning](learning/README.md).

| Step | Topic | Where | Run |
|---|---|---|---|
| 0 | Install and set up | [setup](setup-and-troubleshooting.md) | `./mvnw -v` |
| 0b | Worked example: a live cricket scoreboard ([guide](learning/worked-example-cricket.md)) | `lesson00_cricket_worked_example`, `pages/ScoreboardPage` | `./mvnw test -Dsuite=suites/cricket.xml` |
| 1 | Project setup, the Maven build, suites | `pom.xml`, `suites/certification.xml`, `suites/offline.xml` | `./mvnw test -Dsuite=suites/offline.xml` |
| 2 | Settings and secrets | `config/FrameworkConfig`, `config/LambdaTestCredentials` | `offline/FrameworkConfigTest` |
| 3 | Starting a browser: local, Grid, cloud | `driver/DriverFactory`, `ExecutionTarget`, `BrowserOptionsFactory` | `offline/ExecutionTargetTest` |
| 4 | W3C capabilities and `LT:Options` | `driver/LambdaTestOptionsFactory` | `offline/CapabilitiesTest` |
| 5 | A first test: locators, clicks, typing, select, navigation | `lesson01_script/PlaygroundScriptTest` | `./mvnw test` |
| 6 | Mouse actions and keys (the slider) | `lesson01_script`, `pages/SliderPage` | `./mvnw test` |
| 7 | Page Object Model, fluent API | `pages/*`, `lesson02_page_objects` | `./mvnw test -Dsuite=suites/lessons.xml` |
| 7b | PageFactory and `@FindBy` (the original page objects' style) | `pages/SimpleFormFactoryPage`, `lesson02_page_objects/PlaygroundPageFactoryTest` | suites/lessons.xml |
| 8 | Waits and assertions, soft assertions | `pages/BasePage`, `lesson03_waits_assertions` | suites/lessons.xml |
| 9 | Form validation the browser does | `InputFormPage.validationMessage`, lesson 3 and 4 | suites/lessons.xml |
| 10 | Data-driven tests | `lesson04_data_driven`, `pages/ContactDetails` (builder) | suites/lessons.xml |
| 11 | Tags and groups | `groups = "smoke"` | `-Dsuite=suites/lessons.xml -Dgroups=smoke` |
| 12 | Listeners, screenshots on failure, cloud status | `lesson05_listeners_retry/CloudStatusListener` | suites/lessons.xml |
| 13 | Retries | `lesson05_listeners_retry/RetryOnceAnalyzer`, `offline/RetryOnceAnalyzerTest` | suites/offline.xml |
| 14 | Parallel runs and `ThreadLocal` | `support/DriverContext`, `parallel=` in the suites | suites/certification.xml, suites/lessons.xml |
| 15 | Cross-browser runs | `suites/certification.xml` parameters, `-Dlocal.browser` | `-Dlocal.browser=firefox` |
| 16 | Selenium Grid in Docker | `docker-compose.yml` | `docker compose up -d`, `-Dgrid.url=...` |
| 17 | Cloud execution on LambdaTest | `LT_USERNAME`, `LT_ACCESS_KEY` | `./mvnw test` with both set |
| 18 | LambdaTest Tunnel (local pages on the cloud) | `-Dlt.tunnel=true` | [tunnel](setup-and-troubleshooting.md#lambdatest-tunnel) |
| 18b | Playwright for Java on the same cloud | `driver/PlaywrightCloudEndpoint`, `lesson06_playwright/PlaywrightSimpleFormTest` | `./mvnw test -Dsuite=suites/playwright.xml` |
| 19 | Test isolation and a local test site | `support/PracticeSite`, `practice-site/` | `offline/PracticeSiteTest` |
| 20 | CI/CD | `.github/workflows/ci.yml` | every push |
| 21 | Interview questions | [interview prep](interview-prep.md) | |

## Exercises

1. **Lesson 1:** add a fourth scenario to `PlaygroundScriptTest` for the Checkbox Demo page of the
   live playground. Then notice how long the method gets: that is the reason for lesson 2.
2. **Lesson 2:** write a `CheckboxPage` page object and a test for it. Add the page to
   `practice-site/` so it runs offline too (copy the ids from the live page).
3. **Lesson 3:** replace one `wait.until(...)` with `Thread.sleep(2000)` and run the suite with
   `-Dlocal.browser=firefox` a few times. Why does it pass sometimes and fail other times?
4. **Lesson 4:** read the `invalidForms` rows from a CSV file in `src/test/resources` instead of
   the array. Keep the builder.
5. **Lesson 5:** make a test fail on purpose and find its screenshot in `target/screenshots`.
6. **Parallel:** set `thread-count="6"` in `suites/lessons.xml`. What happens to the run time, and to
   your machine?
7. **Grid:** start the Grid, open `http://localhost:4444/ui` and watch the sessions while
   `suites/lessons.xml` runs with `-Dgrid.url=http://localhost:4444`.
8. **Playwright (lesson 6):** run `suites/playwright.xml` locally, then compare `PlaywrightSimpleFormTest` with `PlaygroundScriptTest`: where did the waits go? With LambdaTest keys set, run it again and find the session on the dashboard.
9. **Cloud:** with a free LambdaTest account, run `suites/certification.xml` and compare the four sessions on
   the dashboard: video, screenshots, network log.

## What to learn next

- Selenium BiDi (network interception, console logs) in Selenium 4.
- Playwright for Java, to compare a second browser-automation API.
- Allure or Extent reports on top of TestNG.
- API tests with REST Assured alongside UI tests.
