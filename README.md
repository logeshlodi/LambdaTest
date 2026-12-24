# LambdaTest

Need to run the testng.xml file or Run the Lambdatest_playground.java file under the com.lambdatest as TestNG Test

## Running it

From `Selenium_Java_101_Certification/` (Maven wrapper, Java 25):

```
./mvnw test                                  # testng.xml; see below for where it runs
./mvnw test -Dheadless=true                  # the same, headless (what CI runs)
./mvnw test -Dlocal.browser=firefox          # local Firefox (or edge) instead of Chrome
./mvnw test -Dapp.url=https://www.lambdatest.com/selenium-playground/   # local browser, live pages
```

- **On LambdaTest:** set the environment variables `LT_USERNAME` and `LT_ACCESS_KEY` (from your
  LambdaTest profile). The suite then runs on the LambdaTest grid with the browsers and platforms
  in `testng.xml`, against the live playground. Credentials are read from the environment only;
  nothing is stored in the code.
- **Without those variables:** each `<test>` in `testng.xml` runs on a local browser against
  `practice-site/`, a small local copy of the three playground pages the test uses (same link
  texts, ids and labels), so the same steps and checks run with no account and no internet.
- A failed check or a browser that does not start now fails the test (before, every exception
  was only printed and the test always passed).

CI (`.github/workflows/ci.yml`): `testng.xml` on headless Chrome (Ubuntu, Windows) and headless
Firefox (Ubuntu) against the local pages on every push and pull request. Weekly and on
"Run workflow", two non-blocking jobs: the live playground on a local Chrome, and the LambdaTest
grid (only when the `LT_USERNAME` and `LT_ACCESS_KEY` repository secrets are set).

## Laptop files (December 2026)

Work from an old laptop clone was pushed to the `laptop-files` branch (commit `749a143`, 34 files).
What came into `main`:

| Laptop change | Where it is now |
|---------------|-----------------|
| `.gitignore`: `/.apt_generated/`, `/.apt_generated_tests/` (Eclipse annotation-processing output) | `Selenium_Java_101_Certification/.gitignore` |
| `pom.xml`: `slf4j-simple` logging backend | `Selenium_Java_101_Certification/pom.xml`, with `slf4j-api` pinned to the same 2.0.x version so the backend loads |
| `pom.xml`: Java 25 | `maven.compiler.release` 25 |
| `pom.xml`: Selenium 4.25.0, TestNG 7.10.2 | newer: Selenium 4.55.0, TestNG 7.13.0 (as in his other repos) |

Kept on the `laptop-files` branch only:

- The rest of the laptop `pom.xml`: WebDriverManager 5.9.3 (`main` already has 6.1.0),
  `org.json`, Rest Assured 5.5.0 (no class uses `org.json` or Rest Assured yet), and the shorter
  plugin section.
- Eclipse settings (`.classpath`, `.project`, `.settings/*`), `target/` and `test-output/` from a
  local run: created by the IDE and by test runs, not source.
