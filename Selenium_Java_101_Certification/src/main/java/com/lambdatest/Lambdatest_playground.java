package com.lambdatest;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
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

	public static RemoteWebDriver driver = null;
	public String Status = "passed";

	@Parameters({ "browser", "version", "platform" })
	@BeforeClass
	public void setup(String browser, String version, String platform) throws MalformedURLException {
		String username = System.getenv("LT_USERNAME") == null ? "logesh0793.v" : System.getenv("LT_USERNAME");
		String authkey = System.getenv("LT_ACCESS_KEY") == null ? "WVFsp99w4Aty7gc5efrwIdHLuFAIA1SnNs86QiTUHm2awfSlQU"
				: System.getenv("LT_ACCESS_KEY");
		String hub = "@hub.lambdatest.com/wd/hub";

		DesiredCapabilities capabilities = new DesiredCapabilities();
		capabilities.setCapability("browserName", browser );
		capabilities.setCapability("browserVersion", version);
		capabilities.setCapability("build", "Lambatest Selenium 101 Certificate");
		capabilities.setCapability("name", "Lambdatest Assignment Task");
		capabilities.setCapability("platformName", platform);
		//capabilities.setCapability("name", m.getName() + this.getClass().getName());
		capabilities.setCapability("plugin", "java-testNG");
		capabilities.setCapability("network", true);
		capabilities.setCapability("visual", true);
		capabilities.setCapability("video", true);
		capabilities.setCapability("terminal", true);
		capabilities.setCapability("console", true);
		capabilities.setCapability("selenium_version", "4.0.0");
		capabilities.setCapability("idleTimeout", "270");
		capabilities.setCapability("ie.compatibility",11001);
		//capabilities.setCapability("tunnel", true);
		//capabilities.setCapability("proxy", true);

		try {
			driver = new RemoteWebDriver(new URL("https://" + username + ":" + authkey + hub), capabilities);
		} catch (MalformedURLException e) {
			System.out.println("Invalid grid URL");
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}

	}


	@Test
	public void TS() throws IOException {
		try {
			//TS01
			//driver = new ChromeDriver();
			driver.get("https://www.lambdatest.com/selenium-playground/");
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
			
			WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
			WebElement simpleForm = wait.until(ExpectedConditions.visibilityOfElementLocated(By.linkText("Simple Form Demo")));

			//WebElement simpleForm = driver.findElement(By.linkText("Simple Form Demo"));
			simpleForm.submit();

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
			WebElement vldMessage= driver.findElement(By.xpath("//p[@class='success-msg hidden']"));
			String validationMessage = vldMessage.getText();
			Assert.assertEquals(validation, validationMessage);

			System.out.println("Text obtained is " + validationMessage);

			if (validationMessage.contains(validation)) {

				System.out.println("Expected text is obtained");

			} else {

				System.out.println("Expected text is not obtained");

			}

		} catch (Exception e) {
			System.out.println(e.getMessage());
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
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
			((JavascriptExecutor) driver).executeScript("lambda-status=" + Status);
			driver.quit();
		}
	}

}
