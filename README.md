# LambdaTest Selenium 101

The Selenium 101 certification assignment from LambdaTest (now called TestMu AI), kept as a
learning repo: one TestNG suite that runs the same test on a local browser, on a Selenium Grid
in Docker, or on the LambdaTest cloud grid.

> Full docs, the learning path and interview notes follow in the next modernization pull requests.

## Running it

Needs Java 21 or newer (CI uses 25). The Maven wrapper downloads Maven.

```
./mvnw test                                   # testng.xml on local Chrome against the local practice pages
./mvnw test -Dheadless=true                   # the same, headless (what CI runs)
./mvnw test -Dlocal.browser=firefox           # or edge
./mvnw test -Dsuite=offline.xml               # checks that need no browser
./mvnw test -Dsuite=lessons.xml               # lessons 2 to 5, three tests at a time
./mvnw test -Dsuite=lessons.xml -Dgroups=smoke   # only the tests tagged "smoke"
docker compose up -d && ./mvnw test -Dgrid.url=http://localhost:4444   # on a Selenium Grid
./mvnw test -Dapp.url=https://www.lambdatest.com/selenium-playground/  # the live playground
```

On Java 21: add `-Djava.release=21`.

**On LambdaTest:** set the environment variables `LT_USERNAME` and `LT_ACCESS_KEY` from your
LambdaTest profile. Each `<test>` in `testng.xml` then runs on the cloud with its own browser,
version and platform, against the live playground. Credentials are read from the environment
only; nothing is stored in the code.

Where things are:

- `src/main/java/com/lodi/lambdatest/config`: settings (`config.properties` defaults, `-D` overrides) and credentials.
- `src/main/java/com/lodi/lambdatest/driver`: the driver factory for local, Grid and LambdaTest runs.
- `src/main/java/com/lodi/lambdatest/pages`: page objects for the three playground pages.
- `src/test/java/com/lodi/lambdatest/t01_script`: lesson 1, the original assignment as one script.
- `t02_page_objects`, `t03_waits_assertions`, `t04_data_driven`, `t05_listeners_retry`: lessons 2 to 5.
- `src/test/java/com/lodi/lambdatest/offline`: tests with no browser.
- `src/test/resources/practice-site`: a local copy of the three playground pages, served over HTTP.
