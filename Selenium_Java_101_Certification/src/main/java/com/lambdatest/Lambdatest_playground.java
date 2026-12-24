package com.lambdatest;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Parameters;
import org.testng.annotations.Test;

import com.page_objects.DragDropSliders;
import com.page_objects.InputForm;
import com.page_objects.SimpleFormDemo;
import com.webdriver.manager.DriverManager;

public class Lambdatest_playground {

	/** The live playground. The LambdaTest cloud browsers always open this one. */
	public static final String LIVE_URL = "https://www.lambdatest.com/selenium-playground/";

	/** The local copy of the three playground pages, used without LambdaTest credentials and in CI. */
	public static final Path LOCAL_PAGES = Path.of("practice-site", "index.html");

	// One driver per <test> in testng.xml: the suite runs its tests in parallel, so a static
	// driver would be shared by all four.
	public RemoteWebDriver driver = null;
	public String Status = "passed";
	private boolean onLambdaTest;

	/**
	 * Credentials come only from the environment (LT_USERNAME and LT_ACCESS_KEY). With both set,
	 * the test runs on the LambdaTest grid with the browser, version and platform from testng.xml.
	 * Without them it runs on a local browser (-Dlocal.browser, default chrome; -Dheadless=true
	 * in CI) against the local practice pages, so the same steps and checks still run.
	 */
	@Parameters({ "browser", "version", "platform" })
	@BeforeClass
	public void setup(String browser, String version, String platform) throws MalformedURLException {
		String username = System.getenv("LT_USERNAME");
		String authkey = System.getenv("LT_ACCESS_KEY");
		onLambdaTest = username != null && !username.isBlank() && authkey != null && !authkey.isBlank();

		if (!onLambdaTest) {
			String localBrowser = System.getProperty("local.browser", "chrome");
			System.out.println("LT_USERNAME / LT_ACCESS_KEY not set: running on local " + localBrowser
					+ " instead of LambdaTest " + browser + " " + version + " on " + platform);
			driver = newLocalDriver(localBrowser, Boolean.getBoolean("headless"));
			return;
		}

		String hub = "https://hub.lambdatest.com/wd/hub";

		// Selenium 4 sends W3C capabilities, so the LambdaTest settings go in "LT:Options".
		Map<String, Object> ltOptions = new HashMap<>();
		ltOptions.put("username", username);
		ltOptions.put("accessKey", authkey);
		ltOptions.put("build", "Lambatest Selenium 101 Certificate");
		ltOptions.put("name", "Lambdatest Assignment Task");
		ltOptions.put("plugin", "java-testNG");
		ltOptions.put("network", true);
		ltOptions.put("visual", true);
		ltOptions.put("video", true);
		ltOptions.put("terminal", true);
		ltOptions.put("console", true);
		ltOptions.put("idleTimeout", 270);
		ltOptions.put("w3c", true);
		//ltOptions.put("tunnel", true);

		DesiredCapabilities capabilities = new DesiredCapabilities();
		capabilities.setCapability("browserName", browser );
		capabilities.setCapability("browserVersion", version);
		capabilities.setCapability("platformName", platform);
		capabilities.setCapability("LT:Options", ltOptions);

		// A failure here now stops the test (before, it was only printed and the test went on
		// with no browser).
		driver = new RemoteWebDriver(new URL(hub), capabilities);
	}

	static RemoteWebDriver newLocalDriver(String browser, boolean headless) {
		switch (browser.trim().toLowerCase()) {
		case "firefox": {
			FirefoxOptions options = new FirefoxOptions();
			if (headless) {
				options.addArguments("-headless", "-width=1920", "-height=1080");
			}
			return new FirefoxDriver(options);
		}
		case "edge": {
			EdgeOptions options = new EdgeOptions();
			if (headless) {
				options.addArguments("--headless=new", "--window-size=1920,1080");
			}
			return new EdgeDriver(options);
		}
		case "chrome": {
			ChromeOptions options = new ChromeOptions();
			if (headless) {
				options.addArguments("--headless=new", "--window-size=1920,1080");
			}
			return new ChromeDriver(options);
		}
		default:
			throw new IllegalArgumentException("Unknown -Dlocal.browser=" + browser + " (use chrome, firefox or edge)");
		}
	}

	/** -Dapp.url wins; the cloud uses the live playground; a local browser uses the local pages. */
	String startUrl() {
		String url = System.getProperty("app.url", "").trim();
		if (!url.isEmpty()) {
			return url;
		}
		return onLambdaTest ? LIVE_URL : LOCAL_PAGES.toAbsolutePath().toUri().toString();
	}

	@Test
	public void TS() throws IOException {
		try {
			//TS01
			//driver = new ChromeDriver();
			String url = startUrl();
			System.out.println("Opening " + url);
			driver.get(url);
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
			
			WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
			WebElement simpleForm = wait.until(ExpectedConditions.visibilityOfElementLocated(By.linkText("Simple Form Demo")));

			//WebElement simpleForm = driver.findElement(By.linkText("Simple Form Demo"));
			// click(), not submit(): the link is not inside a form, so submit() threw an exception
			// (which the old catch block hid, so nothing below ever ran).
			simpleForm.click();

			String message = "Welcome to LambdaTest";
			WebElement messageText = driver.findElement(By.id("user-message"));
			messageText.sendKeys(message);

			WebElement messageButton = driver.findElement(By.xpath("//button[text()='Get Checked value']"));
			messageButton.click();

			WebElement messageVLD = driver.findElement(By.xpath("//label[text()='Your Message: ']/following::p"));
			String messageValidation = messageVLD.getText();
			Assert.assertEquals(message, messageValidation);

			System.out.println("Text obtained is " + messageValidation);

			if (messageValidation.contains(message)) {

				System.out.println("Expected text is obtained");

			} else {

				System.out.println("Expected text is not obtained");

			}

			driver.navigate().back();
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));

			//TS02
			WebElement dragForm = driver.findElement(By.linkText("Drag & Drop Sliders"));
			dragForm.click();

			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));

			Actions action = new Actions(driver);
			WebElement dragSlider = driver.findElement(By.xpath("//input[@value='15']"));
			action.dragAndDropBy(dragSlider, 118, 0).perform();
			
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));	

			String output = "95";
			WebElement dropSlider = driver.findElement(By.xpath("//input[@value='15']/following::output"));
			String outputValidation = dropSlider.getText();
			Assert.assertEquals(output, outputValidation);

			System.out.println("Text obtained is " + outputValidation);

			if (outputValidation.contains(output)) {

				System.out.println("Expected text is obtained");

			} else {

				System.out.println("Expected text is not obtained");

			}
			
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));	


			driver.navigate().back();
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));	

			//TS03
			WebElement inputForm = driver.findElement(By.linkText("Input Form Submit"));
			inputForm.click();

			WebElement submitBtn = driver.findElement(By.xpath("//button[text()='Submit']"));
			submitBtn.click();

			WebElement name = driver.findElement(By.name("name"));
			name.sendKeys("Logesh V");

			WebElement email = driver.findElement(By.id("inputEmail4"));
			email.sendKeys("logesh@test.com");

			WebElement password = driver.findElement(By.id("inputPassword4"));
			password.sendKeys("Test@123");

			WebElement company = driver.findElement(By.id("company"));
			company.sendKeys("Mindtree");

			WebElement website= driver.findElement(By.id("websitename"));
			website.sendKeys("www.google.co.in");


			WebElement country= driver.findElement(By.name("country"));
			Select select = new Select(country);
			select.selectByVisibleText("United States");

			WebElement city= driver.findElement(By.id("inputCity"));
			city.sendKeys("Chennai");

			WebElement address1= driver.findElement(By.id("inputAddress1"));
			address1.sendKeys("OMR Rd");

			WebElement address2= driver.findElement(By.id("inputAddress2"));
			address2.sendKeys("Taramani");

			WebElement state= driver.findElement(By.id("inputState"));
			state.sendKeys("Tamil Nadu");

			WebElement zipcode= driver.findElement(By.id("inputZip"));
			zipcode.sendKeys("600113");

			submitBtn.click();

			String validation = "Thanks for contacting us, we will get back to you shortly.";
			// The live page removes "hidden" from the class once the message shows, so the old
			// exact-class XPath only matched while the message was still hidden.
			WebElement vldMessage= wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//p[contains(@class,'success-msg')]")));
			String validationMessage = vldMessage.getText();
			Assert.assertEquals(validation, validationMessage);

			System.out.println("Text obtained is " + validationMessage);

			if (validationMessage.contains(validation)) {

				System.out.println("Expected text is obtained");

			} else {

				System.out.println("Expected text is not obtained");

			}

		} catch (RuntimeException | AssertionError e) {
			// Before, every failure was only printed here, so the test always passed.
			Status = "failed";
			System.out.println("Test failed: " + e.getMessage());
			throw e;
		}
	}

	//@Test(priority = 1)
	public void TS01() throws IOException {
		//DriverManager.launchBrowser();
		//DriverManager.launcdDriver();

		PageFactory.initElements(DriverManager.getDriver(), SimpleFormDemo.getInstance());
		SimpleFormDemo.SIMPLEFORM.click();

		String message = "Welcome to LambdaTest";
		SimpleFormDemo.MESSAGE.sendKeys(message);
		SimpleFormDemo.MESSAGEBTN.click();

		String messageValidation = SimpleFormDemo.MESSAGEVLD.getText();
		Assert.assertEquals(message, messageValidation);

		System.out.println("Text obtained is " + messageValidation);

		if (messageValidation.contains(message)) {

			System.out.println("Expected text is obtained");

		} else {

			System.out.println("Expected text is not obtained");

		}
	}

	//@Test(priority = 2)
	public void TS02() throws IOException {
		DriverManager.launchBrowser();
		DriverManager.launcdDriver();

		PageFactory.initElements(DriverManager.getDriver(), DragDropSliders.getInstance());
		DragDropSliders.DRAGFORM.click();

		DriverManager.driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
		Actions action = new Actions(DriverManager.driver);
		action.dragAndDropBy(DragDropSliders.DRAGSLIDER, 118, 0).perform();

		String output = "95";
		String outputValidation = DragDropSliders.DROPSLIDER.getText();
		Assert.assertEquals(output, outputValidation);

		System.out.println("Text obtained is " + outputValidation);

		if (outputValidation.contains(output)) {

			System.out.println("Expected text is obtained");

		} else {

			System.out.println("Expected text is not obtained");

		}
	}

	//@Test(priority = 3)
	public void TS03() throws IOException {
		DriverManager.launchBrowser();
		//DriverManager.launcdDriver();

		PageFactory.initElements(DriverManager.getDriver(), InputForm.getInstance());
		InputForm.INPUTFORM.click();

		InputForm.SUBMITBTN.click();

		// String errorMessage = "Please fill in the fields";

		InputForm.NAME.sendKeys("Logesh V");
		InputForm.EMAIL.sendKeys("logesh@test.com");
		InputForm.PASSWORD.sendKeys("Test@123");
		InputForm.COMPANY.sendKeys("Mindtree");
		InputForm.WEBSITE.sendKeys("www.google.co.in");

		Select select = new Select(InputForm.COUNTRY);
		select.selectByVisibleText("United States");

		InputForm.CITY.sendKeys("Chennai");
		InputForm.ADDRESS1.sendKeys("OMR Rd");
		InputForm.ADDRESS2.sendKeys("Taramani");
		InputForm.STATE.sendKeys("Tamil Nadu");
		InputForm.ZIPCODE.sendKeys("600113");
		InputForm.SUBMITBTN.click();

		String validation = "Thanks for contacting us, we will get back to you shortly.";
		String validationMessage = InputForm.VALIDATIONMSG.getText();
		Assert.assertEquals(validation, validationMessage);

		System.out.println("Text obtained is " + validationMessage);

		if (validationMessage.contains(validation)) {

			System.out.println("Expected text is obtained");

		} else {

			System.out.println("Expected text is not obtained");

		}
	}

	@AfterClass
	public void tearDown() throws Exception {
		if (driver != null) {
			if (onLambdaTest) {
				// Marks the session passed or failed in the LambdaTest dashboard (cloud only).
				((JavascriptExecutor) driver).executeScript("lambda-status=" + Status);
			}
			driver.quit();
			driver = null;
		}
	}

}
