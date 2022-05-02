package com.page_objects;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import com.webdriver.manager.DriverManager;

public class SimpleFormDemo {

	WebDriver driver = DriverManager.getDriver();

	private static SimpleFormDemo SimpleInstance;

	private SimpleFormDemo() {

	}

	public static SimpleFormDemo getInstance() {

		if (SimpleInstance == null) {
			SimpleInstance = new SimpleFormDemo();
		}
		return SimpleInstance;

	}

	// Using Page Factory
	@FindBy(linkText = "Simple Form Demo")
	public static WebElement SIMPLEFORM;
	@FindBy(id = "user-message")
	public static WebElement MESSAGE;
	@FindBy(xpath = "//button[text()='Get Checked value']")
	public static WebElement MESSAGEBTN;
	@FindBy(xpath = "//label[text()='Your Message: ']/following::p")
	public static WebElement MESSAGEVLD;

}