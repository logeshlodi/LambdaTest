package com.lodi.lambdatest.t01_script;

import static org.assertj.core.api.Assertions.assertThat;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;
import org.testng.annotations.Test;

import com.lodi.lambdatest.config.Settings;
import com.lodi.lambdatest.driver.BrowserSpec;
import com.lodi.lambdatest.driver.DriverFactory;
import com.lodi.lambdatest.driver.ExecutionTarget;
import com.lodi.lambdatest.driver.LiveSiteCheck;
import com.lodi.lambdatest.support.FailureDetails;
import com.lodi.lambdatest.support.PracticeSite;

/**
 * Lesson 1: the Selenium 101 certification assignment as one script.
 *
 * <p>This is the original {@code com.lambdatest.Lambdatest_playground} test, kept in the same
 * shape (three scenarios in one method, locators written inline) so you can compare it with the
 * page-object version in lesson 2. What changed and why:
 * <ul>
 * <li>The driver comes from {@link DriverFactory}: the same test runs on a local browser, a Grid or
 * LambdaTest. The credentials that were typed into this class now come from the environment.</li>
 * <li>Checks use AssertJ and a failure fails the test. The old {@code catch (Exception e)} printed
 * every error and the test always passed.</li>
 * <li>An explicit wait replaces the repeated {@code implicitlyWait(20s)} calls. Mixing implicit and
 * explicit waits makes timeouts unpredictable.</li>
 * <li>The button and output locators use ids. The live page changed the button text to
 * "Get Checked Value", which broke the old text-based XPath.</li>
 * <li>The slider is moved by a drag and then exact arrow-key presses, so the result no longer
 * depends on the window width.</li>
 * <li>The form uses made-up test data instead of a real name and employer.</li>
 * </ul>
 */
public class PlaygroundScriptTest {

	private WebDriver driver;
	private WebDriverWait wait;
	private ExecutionTarget target;

	@Parameters({ "browser", "version", "platform" })
	@BeforeClass
	public void setUp(@Optional("Chrome") String browser, @Optional("latest") String version,
			@Optional("Windows 11") String platform) {
		target = DriverFactory.currentTarget();
		driver = DriverFactory.start(new BrowserSpec(browser, version, platform), "Selenium 101 assignment");
		wait = new WebDriverWait(driver, Settings.waitTimeout());
	}

	@Test(description = "Simple form, slider and input form on the Selenium Playground")
	public void playgroundAssignment() {
		try {
			runAssignment();
		} catch (TimeoutException e) {
			// The live site can answer with a "verify you are human" page; skip then (see LiveSiteCheck).
			LiveSiteCheck.skipIfBotCheck(driver);
			throw e;
		}
	}

	private void runAssignment() {
		String localPages = target == ExecutionTarget.LAMBDATEST && !Settings.flag("lt.tunnel") ? null
				: PracticeSite.homeUrl();
		driver.get(DriverFactory.startUrl(target, java.util.Optional.ofNullable(localPages)));

		// Scenario 1: Simple Form Demo. Type a message and check that the page shows it back.
		wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Simple Form Demo"))).click();
		String message = "Welcome to LambdaTest";
		driver.findElement(By.cssSelector("input#user-message")).sendKeys(message);
		driver.findElement(By.id("showInput")).click();
		WebElement shown = driver.findElement(By.id("message"));
		wait.until(ExpectedConditions.textToBePresentInElement(shown, message));
		assertThat(shown.getText()).isEqualTo(message);
		driver.navigate().back();

		// Scenario 2: Drag & Drop Sliders. Move the slider that starts at 15 to 95.
		wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Drag & Drop Sliders"))).click();
		// The output has an id; the slider is the range input just before it.
		WebElement output = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("rangeSuccess")));
		WebElement slider = driver.findElement(By.xpath("//output[@id='rangeSuccess']/preceding-sibling::input[@type='range']"));
		moveSliderTo(slider, output, 95);
		assertThat(output.getText()).isEqualTo("95");
		driver.navigate().back();

		// Scenario 3: Input Form Submit. Submitting the empty form must show the browser's
		// "fill in this field" check; the filled form must show the thank-you message.
		wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Input Form Submit"))).click();
		WebElement submit = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Submit']")));
		submit.click();
		assertThat(driver.findElement(By.name("name")).getDomProperty("validationMessage")).isNotBlank();

		driver.findElement(By.name("name")).sendKeys("Test User");
		driver.findElement(By.id("inputEmail4")).sendKeys("test.user@example.com");
		driver.findElement(By.id("inputPassword4")).sendKeys("Not-a-real-password-1");
		driver.findElement(By.id("company")).sendKeys("Example Ltd");
		driver.findElement(By.id("websitename")).sendKeys("https://example.com");
		new Select(driver.findElement(By.name("country"))).selectByVisibleText("United States");
		driver.findElement(By.id("inputCity")).sendKeys("Chennai");
		driver.findElement(By.id("inputAddress1")).sendKeys("1 Test Street");
		driver.findElement(By.id("inputAddress2")).sendKeys("Block A");
		driver.findElement(By.id("inputState")).sendKeys("Tamil Nadu");
		driver.findElement(By.id("inputZip")).sendKeys("600001");
		submit.click();

		WebElement thanks = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("p.success-msg")));
		assertThat(thanks.getText()).isEqualTo("Thanks for contacting us, we will get back to you shortly.");
	}

	/**
	 * Drags the thumb most of the way, then presses the arrow keys until the output shows the
	 * value. A drag alone lands on a different value for each browser and window width.
	 */
	private void moveSliderTo(WebElement slider, WebElement output, int value) {
		int min = Integer.parseInt(slider.getDomProperty("min"));
		int max = Integer.parseInt(slider.getDomProperty("max"));
		int width = slider.getRect().getWidth();
		// Actions press the middle of the element, which is the middle of the range, so the
		// offset is measured from there (the old fixed 118 px only fitted one page width).
		double middle = (min + max) / 2.0;
		int offset = (int) Math.round((value - middle) / (max - min) * width * 0.9);
		new Actions(driver).dragAndDropBy(slider, offset, 0).perform();
		for (int presses = 0; presses < max - min; presses++) {
			int now = Integer.parseInt(output.getText().trim());
			if (now == value) {
				return;
			}
			slider.sendKeys(now < value ? Keys.ARROW_RIGHT : Keys.ARROW_LEFT);
		}
	}

	/** Marks the session passed or failed on the LambdaTest dashboard (cloud only). */
	@AfterMethod(alwaysRun = true)
	public void reportStatus(ITestResult result) {
		if (!result.isSuccess()) {
			FailureDetails.log(driver, result.getTestContext().getName());
		}
		if (driver != null && target == ExecutionTarget.LAMBDATEST) {
			((JavascriptExecutor) driver).executeScript("lambda-status=" + (result.isSuccess() ? "passed" : "failed"));
		}
	}

	@AfterClass(alwaysRun = true)
	public void tearDown() {
		if (driver != null) {
			driver.quit();
			driver = null;
		}
	}
}
