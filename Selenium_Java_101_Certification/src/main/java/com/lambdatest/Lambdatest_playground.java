package com.lambdatest;

import java.io.IOException;
import java.lang.reflect.Method;
import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.page_objects.DragDropSliders;
import com.page_objects.InputForm;
import com.page_objects.SimpleFormDemo;
import com.webdriver.manager.DriverManager;

public class Lambdatest_playground {

	private RemoteWebDriver driver;
	private String Status = "failed";

	// @BeforeMethod
	public void setup(Method m, ITestContext ctx) throws MalformedURLException {
		String username = System.getenv("LT_USERNAME") == null ? "logesh.v" : System.getenv("LT_USERNAME");
		String authkey = System.getenv("LT_ACCESS_KEY") == null ? "ZjW1t5ZBdUxnzUa6mNkaJT9K29WphfNPrPYiTNGzFuDSmnItbL"
				: System.getenv("LT_ACCESS_KEY");
		String hub = "@hub.lambdatest.com/wd/hub";

		DesiredCapabilities capabilities = new DesiredCapabilities();
		capabilities.setCapability("browserName", "Chrome");
		capabilities.setCapability("browserVersion", "88.0");
		capabilities.setCapability("build", "Lambatest Selenium 101 Certificate");
		capabilities.setCapability("name", "your test name");
		capabilities.setCapability("platformName", "Windows 10");
		capabilities.setCapability("name", m.getName() + this.getClass().getName());
		capabilities.setCapability("plugin", "git-testng");

		String[] Tags = new String[] { "Feature", "Magicleap", "Severe" };
		capabilities.setCapability("tags", Tags);

		driver = new RemoteWebDriver(new URL("https://" + username + ":" + authkey + hub), capabilities);
	}

	// @BeforeMethod
	public void setup1(Method m, ITestContext ctx) throws MalformedURLException {
		String username = System.getenv("LT_USERNAME") == null ? "logesh.v" : System.getenv("LT_USERNAME");
		String authkey = System.getenv("LT_ACCESS_KEY") == null ? "ZjW1t5ZBdUxnzUa6mNkaJT9K29WphfNPrPYiTNGzFuDSmnItbL"
				: System.getenv("LT_ACCESS_KEY");
		String hub = "@hub.lambdatest.com/wd/hub";

		DesiredCapabilities capabilities = new DesiredCapabilities();
		capabilities.setCapability("browserName", "Edge");
		capabilities.setCapability("browserVersion", "87.0");
		capabilities.setCapability("build", "Lambatest Selenium 101 Certificate");
		capabilities.setCapability("name", "your test name");
		capabilities.setCapability("platformName", "macOS Sierra");
		capabilities.setCapability("name", m.getName() + this.getClass().getName());
		capabilities.setCapability("plugin", "git-testng");

		String[] Tags = new String[] { "Feature", "Magicleap", "Severe" };
		capabilities.setCapability("tags", Tags);

		driver = new RemoteWebDriver(new URL("https://" + username + ":" + authkey + hub), capabilities);
	}

	// @BeforeMethod
	public void setup2(Method m, ITestContext ctx) throws MalformedURLException {
		String username = System.getenv("LT_USERNAME") == null ? "logesh.v" : System.getenv("LT_USERNAME");
		String authkey = System.getenv("LT_ACCESS_KEY") == null ? "ZjW1t5ZBdUxnzUa6mNkaJT9K29WphfNPrPYiTNGzFuDSmnItbL"
				: System.getenv("LT_ACCESS_KEY");
		String hub = "@hub.lambdatest.com/wd/hub";

		DesiredCapabilities capabilities = new DesiredCapabilities();
		capabilities.setCapability("browserName", "Firefox");
		capabilities.setCapability("browserVersion", "82.0");
		capabilities.setCapability("build", "Lambatest Selenium 101 Certificate");
		capabilities.setCapability("name", "your test name");
		capabilities.setCapability("platformName", "Windows 7");
		capabilities.setCapability("name", m.getName() + this.getClass().getName());
		capabilities.setCapability("plugin", "git-testng");

		String[] Tags = new String[] { "Feature", "Magicleap", "Severe" };
		capabilities.setCapability("tags", Tags);

		driver = new RemoteWebDriver(new URL("https://" + username + ":" + authkey + hub), capabilities);
	}

	// @BeforeMethod
	public void setup4(Method m, ITestContext ctx) throws MalformedURLException {
		String username = System.getenv("LT_USERNAME") == null ? "logesh.v" : System.getenv("LT_USERNAME");
		String authkey = System.getenv("LT_ACCESS_KEY") == null ? "ZjW1t5ZBdUxnzUa6mNkaJT9K29WphfNPrPYiTNGzFuDSmnItbL"
				: System.getenv("LT_ACCESS_KEY");
		String hub = "@hub.lambdatest.com/wd/hub";

		DesiredCapabilities capabilities = new DesiredCapabilities();
		capabilities.setCapability("build", "Lambatest Selenium 101 Certificate");
		capabilities.setCapability("name", "your test name");
		capabilities.setCapability("platform", "Windows 10");
		capabilities.setCapability("browserName", "Internet Explorer");
		capabilities.setCapability("version", "11.0");
		capabilities.setCapability("ie.compatibility", 11001);
		capabilities.setCapability("name", m.getName() + this.getClass().getName());
		capabilities.setCapability("plugin", "git-testng");

		String[] Tags = new String[] { "Feature", "Magicleap", "Severe" };
		capabilities.setCapability("tags", Tags);

		driver = new RemoteWebDriver(new URL("https://" + username + ":" + authkey + hub), capabilities);
	}

	@Test(priority = 1)
	public void TS01() throws IOException {
		DriverManager.launchBrowser();
		DriverManager.launcdDriver();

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

	@Test(priority = 2)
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

	@Test(priority = 3)
	public void TS03() throws IOException {
		DriverManager.launchBrowser();
		DriverManager.launcdDriver();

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

}
