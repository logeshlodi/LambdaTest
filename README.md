# LambdaTest

Need to run the TestNG.xml file or Run the Lambdatest_playground.java file under the com.lambdatest as TestNG Test

## Laptop files (December 2026)

Work from an old laptop clone was pushed to the `laptop-files` branch (commit `749a143`, 34 files).
What came into `main`:

| Laptop change | Where it is now |
|---------------|-----------------|
| `.gitignore`: `/.apt_generated/`, `/.apt_generated_tests/` (Eclipse annotation-processing output) | `Selenium_Java_101_Certification/.gitignore` |
| `pom.xml`: `slf4j-simple` logging backend | `Selenium_Java_101_Certification/pom.xml`, with `slf4j-api` pinned to the same 2.0.x version so the backend loads |

Kept on the `laptop-files` branch only, for the full modernization of this repo:

- The rest of the laptop `pom.xml`: Java 25, Selenium 4.25.0, TestNG 7.10.2, WebDriverManager 5.9.3,
  `org.json`, Rest Assured 5.5.0 (no class uses `org.json` or Rest Assured yet), and the shorter
  plugin section.
- Eclipse settings (`.classpath`, `.project`, `.settings/*`), `target/` and `test-output/` from a
  local run: created by the IDE and by test runs, not source.
