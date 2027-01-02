# Selenium on LambdaTest cheat sheet

One page of the commands and code this repository uses. On Windows use `mvnw.cmd` instead of `./mvnw`. On
a JDK 21 add `-Djava.release=21` to every command. New words are in the [glossary](learning/glossary.md).

## Commands

```bash
./mvnw test                                            # suites/certification.xml: lesson 1 on four browser/platform pairs
./mvnw test -Dsuite=suites/offline.xml                 # checks with no browser and no internet
./mvnw test -Dsuite=suites/cricket.xml                 # the cricket worked example (18 tests)
./mvnw test -Dtest=StrikeRateTest                      # one class (step 1 of the worked example, no browser)
./mvnw test -Dsuite=suites/lessons.xml                 # lessons 2 to 5, three tests at a time
./mvnw test -Dsuite=suites/lessons.xml -Dgroups=smoke  # only tests tagged smoke
./mvnw test -Dsuite=suites/controls.xml -Dcontrols.site=local   # lesson 7 on the local copies
./mvnw test -Dsuite=suites/playwright.xml              # lesson 6, Playwright for Java
./mvnw test -Dheadless=true                            # no browser window (what CI does)
./mvnw test -Dlocal.browser=firefox                    # or edge
./mvnw test -Dwait.seconds=5 -Dretry.count=2           # shorter waits, two retries
./mvnw test -Dapp.url=https://www.lambdatest.com/selenium-playground/   # the live playground
docker compose up -d && ./mvnw test -Dgrid.url=http://localhost:4444    # on the Docker Grid
./mvnw verify -Dsuite=suites/offline.xml && ./mvnw verify -Dheadless=true   # before you push (CONTRIBUTING.md)
```

## Where the browser runs

| You set | `ExecutionTarget` | Browser |
| --- | --- | --- |
| Nothing | `LOCAL` | On this computer, `local.browser` (Chrome by default) |
| `-Dgrid.url=http://localhost:4444` | `GRID` | A `RemoteWebDriver` on the Grid |
| `LT_USERNAME` and `LT_ACCESS_KEY` in the environment | `LAMBDATEST` | A cloud browser with the suite file's browser, version and platform |
| `-Dtarget=local`, `grid` or `lambdatest` | that one | Forced, with a clear error if its settings are missing |
| `-Dlt.tunnel=true` (tunnel running) | `LAMBDATEST` | The cloud browser can open the local practice pages |

```bash
export LT_USERNAME=your-user-name       # PowerShell: $env:LT_USERNAME="your-user-name"
export LT_ACCESS_KEY=your-access-key    # never in a file, never in a screenshot
```

## Start and stop a browser (in this framework)

```java
public class MyTest extends BaseTest {              // fresh browser before each test, quit after, even on failure
    @Test public void works() {
        WebDriver driver = driver();                // from DriverContext (ThreadLocal), wherever it runs
        driver.get(PracticeSite.url("cricket-scoreboard.html"));
    }
}
```

## Locators (in order of preference)

```java
By.id("showInput")
By.cssSelector("[data-testid='score']")
By.name("country")
By.linkText("Simple Form Demo")
By.cssSelector("#batting tbody tr")
By.xpath("//output[@id='rangeSuccess']/preceding-sibling::input[@type='range']")   // walk to a neighbour
```

## Elements

```java
WebElement e = driver.findElement(locator);             // throws if missing
List<WebElement> all = driver.findElements(locator);    // empty list if missing
e.click(); e.sendKeys("text"); e.clear();
e.getText(); e.getDomProperty("value"); e.getDomProperty("validationMessage");
e.isDisplayed(); e.isEnabled(); e.isSelected();
```

## Waits

```java
WebDriverWait wait = new WebDriverWait(driver, FrameworkConfig.waitTimeout());   // wait.seconds
wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
wait.until(ExpectedConditions.elementToBeClickable(locator));
wait.until(ExpectedConditions.not(ExpectedConditions.textToBe(OVERS, "(32.0 ov)")));
wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
new FluentWait<WebDriver>(driver).withTimeout(Duration.ofSeconds(5)).pollingEvery(Duration.ofMillis(200))
        .ignoring(NoSuchElementException.class).until(d -> ...);
// Never: Thread.sleep(2000);
```

## Forms, mouse and keys

```java
new Select(element).selectByVisibleText("Mumbai Mavericks");
new Actions(driver).dragAndDropBy(slider, 120, 0).perform();
slider.sendKeys(Keys.ARROW_RIGHT);
driver.switchTo().frame("name"); driver.switchTo().defaultContent();
driver.switchTo().alert().accept();
```

## TestNG and AssertJ

```java
@Test(groups = "smoke", description = "shows the score")
@Test(dataProvider = "batters", dataProviderClass = CricketData.class)
@Test(retryAnalyzer = RetryOnceAnalyzer.class)
@Test(expectedExceptions = IllegalArgumentException.class)
@DataProvider(name = "batters") public static Object[][] batters() { ... }
assertThat(score).isEqualTo("CHE 182/3");
assertThat(squad).hasSize(5).contains("Sanjay Pillai").doesNotContain("Rohan Iyer");
SoftAssertions softly = new SoftAssertions(); softly.assertThat(a).isTrue(); softly.assertAll();
```

```xml
<suite name="..." parallel="methods" thread-count="3">
  <listeners><listener class-name="...lesson05_listeners_retry.CloudStatusListener"/></listeners>
  <test name="..."><parameter name="browser" value="Chrome"/> ... <classes><class name="..."/></classes></test>
</suite>
```

## LambdaTest capabilities

```java
MutableCapabilities options = LambdaTestOptionsFactory.build(spec, credentials, build, testName, tunnel, tunnelName);
// browserName and browserVersion at the top level; everything else in the "LT:Options" map
((JavascriptExecutor) driver).executeScript("lambda-status=passed");   // what CloudStatusListener does
```

## Where things are

| Looking for | Path |
| --- | --- |
| Default settings | `src/main/resources/config.properties` |
| Settings, secrets, browser start-up | `src/main/java/io/github/logeshlodi/lambdatest/config/`, `driver/` |
| Page objects | `src/main/java/io/github/logeshlodi/lambdatest/pages/` |
| Practice pages | `src/test/resources/practice-site/` |
| Test data | `src/test/resources/data/` |
| Suites | `suites/` |
| Reports | `target/surefire-reports/index.html`, `emailable-report.html` |
| Screenshots of failed tests | `target/screenshots/` |
