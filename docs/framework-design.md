# Framework design

The framework is small on purpose: the lessons are the point. Each part below says why it is
there, when not to use it, and what it costs.

## Layers

```
tests (src/test)            t01..t05, offline            what to check
   │ uses
support (src/test)          BaseTest, DriverContext,     one browser per test, the local site
   │                        PracticeSite
pages (src/main)            BasePage + page objects      how to use each page
   │
driver + config (src/main)  DriverFactory, FrameworkConfig  where the browser runs, settings
```

Tests never create a driver or read a setting directly, and pages never decide where the
browser runs. Changing from a local browser to the cloud changes no test.

## Settings and secrets (`config`)

- **Why:** one place for every setting, with defaults in `config.properties` and overrides on the
  command line, so CI and people run the same code with different values.
- **Security:** credentials are read from the environment only, and `LambdaTestCredentials`
  hides the key in `toString()` so it does not leak into logs.
- **When not to:** a large team may want a typed configuration library (Owner, Typesafe Config) or
  a secrets manager (Vault, Azure Key Vault). For one suite, `Properties` is enough.

## Driver factory and execution targets (`driver`)

- **Pattern:** Factory. `DriverFactory.start` picks local, Grid or LambdaTest from the settings.
- **Why:** the old code had a static `DriverManager` for local runs and separate inline code for
  the cloud. One factory removes the duplication and the static state.
- **W3C options:** `BrowserOptionsFactory` builds `ChromeOptions`, `FirefoxOptions`, `EdgeOptions` or
  `SafariOptions`; `LambdaTestOptionsFactory` adds the vendor map `LT:Options`.
- **Trade-off:** each test pays for a browser start. Sharing a browser per class is faster but
  lets one test's leftovers break the next.

## Page objects (`pages`)

- **Pattern:** Page Object Model with a fluent interface (`openSimpleForm().enterMessage(...).show()`).
- **Why `By` and not `@FindBy`:** lookups happen when the method runs, through an explicit wait,
  so there is no hidden proxy and no stale element after a reload.
- **When not to:** for a one-off script, page objects are overhead (lesson 1 shows that style on
  purpose). For large apps, split pages into components (a header, a table) that pages reuse.

## Test data (`ContactDetails`)

- **Pattern:** Builder over a record. `ContactDetails.valid().email("bad").build()` changes only
  what a test is about.
- **Why:** made-up data in one place; no real names, employers or passwords in tests.
- **Next step:** load rows from CSV or JSON for larger data sets.

## Parallel runs (`DriverContext`)

- **Why:** `parallel="methods"` runs methods of one class on several threads. A `ThreadLocal`
  gives each thread its own driver.
- **Scalability:** limited by CPU and memory locally, by session slots on a Grid, and by your
  plan's concurrency on LambdaTest. Keep `thread-count` at or below those limits.
- **Maintainability:** always remove the value (`DRIVER.remove()`) after quitting, or a thread from
  the pool may see an old driver.

## Listeners and retries (`lesson05_listeners_retry`)

- **Why a listener:** cross-cutting work (cloud status, screenshots) stays out of the tests.
- **Why `IInvokedMethodListener`:** its `afterInvocation` runs while the browser is still open.
- **Retries:** helpful for cloud noise, harmful if they hide real flakiness. Default is one retry,
  and only for tests that opt in.

## Local practice site (`PracticeSite`)

- **Why:** a copy of the three playground pages with the same ids and texts makes every-push CI
  independent of the live site. A weekly live job (also on pull requests) runs lessons 2 to 5
  against the live playground, so a change there is noticed, and lesson 1's script on demoqa.com
  (`-Dscript.site=demoqa`), because the playground shows CI browsers a bot check after the first
  pages of one session and the script visits four.
- **Why HTTP:** a Grid container or a tunnelled cloud browser can open a URL but not a file on your
  disk. The JDK's built-in `HttpServer` needs no extra dependency.
- **Security:** it listens on 127.0.0.1 by default and refuses paths with `..`.
- **Live-site bot checks:** `LiveSiteCheck` recognises a "verify you are human" page and skips the
  test with that reason. It never tries to pass the check.

## Performance

- Headless browsers in CI; four parallel `<test>` blocks in `suites/certification.xml`, three threads in
  `suites/lessons.xml`.
- `visual`, `network` and `video` recordings on LambdaTest add run time; turn them off in
  `LambdaTestOptionsFactory` for large suites.

## What is deliberately not here

- No reporting library: TestNG's own reports are enough for this size.
- No dependency injection framework: constructors pass the driver to pages.
- No BDD layer: the playground scenarios are short and read well as TestNG tests.
