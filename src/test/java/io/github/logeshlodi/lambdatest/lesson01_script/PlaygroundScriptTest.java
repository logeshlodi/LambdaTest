package io.github.logeshlodi.lambdatest.lesson01_script;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.function.IntSupplier;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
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

import io.github.logeshlodi.lambdatest.config.FrameworkConfig;
import io.github.logeshlodi.lambdatest.driver.BrowserSpec;
import io.github.logeshlodi.lambdatest.driver.DriverFactory;
import io.github.logeshlodi.lambdatest.driver.ExecutionTarget;
import io.github.logeshlodi.lambdatest.driver.LiveSiteCheck;
import io.github.logeshlodi.lambdatest.support.FailureDetails;
import io.github.logeshlodi.lambdatest.support.PracticeSite;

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
 *
 * <p>Dec 2026, live runs: the live playground (now www.testmuai.com/selenium-playground) shows a
 * Cloudflare "Just a moment... Performing security verification" page to browsers on CI machines
 * after the first page or two of a session, so this script, which visits four pages in one browser,
 * was skipped on every live run. A bot check is never worked around. With
 * {@code -Dscript.site=demoqa} the same three scenarios run on demoqa.com's similar practice pages
 * (Text Box, Slider, Practice Form), which serve CI browsers; the weekly live job uses that. Without
 * it nothing changes: the local copy of the playground on a local browser or Grid, and the live
 * playground on LambdaTest (or with {@code -Dapp.url=...}).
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
		wait = new WebDriverWait(driver, FrameworkConfig.waitTimeout());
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
		if ("demoqa".equalsIgnoreCase(FrameworkConfig.get("script.site", "playground"))) {
			runAssignmentOnDemoqa();
			return;
		}
		String localPages = target == ExecutionTarget.LAMBDATEST && !FrameworkConfig.flag("lt.tunnel") ? null
				: PracticeSite.homeUrl();
		driver.get(DriverFactory.startUrl(target, java.util.Optional.ofNullable(localPages)));

		// Scenario 1: Simple Form Demo. Type a message and check that the page shows it back.
		wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Simple Form Demo"))).click();
		String message = "Welcome to LambdaTest";
		driver.findElement(By.cssSelector("input#user-message")).sendKeys(message);
		driver.findElement(By.id("showInput")).click();
		WebElement shownMessage = driver.findElement(By.id("message"));
		wait.until(ExpectedConditions.textToBePresentInElement(shownMessage, message));
		assertThat(shownMessage.getText()).isEqualTo(message);
		driver.navigate().back();

		// Scenario 2: Drag & Drop Sliders. Move the slider that starts at 15 to 95.
		wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Drag & Drop Sliders"))).click();
		// The output has an id; the slider is the range input just before it.
		WebElement sliderOutput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("rangeSuccess")));
		WebElement slider = driver.findElement(By.xpath("//output[@id='rangeSuccess']/preceding-sibling::input[@type='range']"));
		moveSliderTo(slider, () -> Integer.parseInt(sliderOutput.getText().trim()), 95);
		assertThat(sliderOutput.getText()).isEqualTo("95");
		driver.navigate().back();

		// Scenario 3: Input Form Submit. Submitting the empty form must show the browser's
		// "fill in this field" check; the filled form must show the thank-you message.
		wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Input Form Submit"))).click();
		WebElement submitButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Submit']")));
		submitButton.click();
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
		submitButton.click();

		WebElement thanksMessage = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("p.success-msg")));
		assertThat(thanksMessage.getText()).isEqualTo("Thanks for contacting us, we will get back to you shortly.");
	}

	/**
	 * The same three scenarios on demoqa.com, a public practice site that serves browsers on CI
	 * machines (the live playground shows them a bot check, see the class comment). Each scenario
	 * keeps its point: a typed message comes back, a slider moves to an exact value, a form is
	 * blocked by the browser's own field check when empty and says thank you when filled. Nothing is
	 * sent anywhere: demoqa's forms only show the values back in the page.
	 */
	private void runAssignmentOnDemoqa() {
		String site = FrameworkConfig.get("demoqa.url", "https://demoqa.com/");

		// Scenario 1: Text Box. Type a name and check that the page shows it back.
		driver.get(site + "text-box");
		String message = "Welcome to LambdaTest";
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("userName"))).sendKeys(message);
		click(driver.findElement(By.id("submit")));
		WebElement shownName = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#output #name")));
		assertThat(shownName.getText()).isEqualTo("Name:" + message);

		// Scenario 2: Slider. demoqa's range input starts at 25 (0 to 100); move it to 95.
		driver.get(site + "slider");
		WebElement slider = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input#slider[type='range']")));
		WebElement sliderValue = driver.findElement(By.id("sliderValue"));
		moveSliderTo(slider, () -> Integer.parseInt(sliderValue.getDomProperty("value").trim()), 95);
		assertThat(sliderValue.getDomProperty("value")).isEqualTo("95");

		// Scenario 3: Practice Form. The empty form must show the browser's "fill in this field"
		// check (the inputs are HTML5 required); the filled form must show the thank-you dialog.
		driver.get(site + "automation-practice-form");
		WebElement submitButton = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("submit")));
		click(submitButton);
		assertThat(driver.findElement(By.id("firstName")).getDomProperty("validationMessage")).isNotBlank();
		By thanksDialog = By.id("example-modal-sizes-title-lg");
		assertThat(driver.findElements(thanksDialog)).as("thank-you dialog after an empty submit").isEmpty();

		driver.findElement(By.id("firstName")).sendKeys("Test");
		driver.findElement(By.id("lastName")).sendKeys("User");
		driver.findElement(By.id("userEmail")).sendKeys("test.user@example.com");
		// The radio button is drawn over by its label, so the label is what a user clicks.
		click(driver.findElement(By.cssSelector("label[for='gender-radio-1']")));
		driver.findElement(By.id("userNumber")).sendKeys("9876543210");
		driver.findElement(By.id("currentAddress")).sendKeys("1 Test Street, Chennai");
		click(submitButton);

		WebElement thanksTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(thanksDialog));
		assertThat(thanksTitle.getText()).isEqualTo("Thanks for submitting the form");
	}

	/**
	 * Scrolls the element to the middle of the window, then clicks it. Public practice sites can
	 * have a banner or advert lying over the bottom of the page; when one takes the click, the
	 * click is sent with JavaScript as a last resort (a user would scroll the banner away).
	 */
	private void click(WebElement element) {
		JavascriptExecutor javascript = (JavascriptExecutor) driver;
		javascript.executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
		try {
			wait.until(ExpectedConditions.elementToBeClickable(element)).click();
		} catch (ElementClickInterceptedException e) {
			javascript.executeScript("arguments[0].click();", element);
		}
	}

	/**
	 * Drags the thumb most of the way, then presses the arrow keys until the page shows the
	 * value. A drag alone lands on a different value for each browser and window width.
	 * {@code shownValue} reads the value the page shows (an output's text, or a field's value).
	 */
	private void moveSliderTo(WebElement slider, IntSupplier shownValue, int targetValue) {
		int min = Integer.parseInt(slider.getDomProperty("min"));
		int max = Integer.parseInt(slider.getDomProperty("max"));
		int width = slider.getRect().getWidth();
		// Actions press the middle of the element, which is the middle of the range, so the
		// offset is measured from there (the old fixed 118 px only fitted one page width).
		double middle = (min + max) / 2.0;
		int offset = (int) Math.round((targetValue - middle) / (max - min) * width * 0.9);
		new Actions(driver).dragAndDropBy(slider, offset, 0).perform();
		for (int presses = 0; presses < max - min; presses++) {
			int currentValue = shownValue.getAsInt();
			if (currentValue == targetValue) {
				return;
			}
			slider.sendKeys(currentValue < targetValue ? Keys.ARROW_RIGHT : Keys.ARROW_LEFT);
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
