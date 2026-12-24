package com.page_objects;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import com.webdriver.manager.DriverManager;

public class InputForm {

	WebDriver driver = DriverManager.getDriver();

	private static InputForm InputInstance;

	private InputForm() {

	}

	public static InputForm getInstance() {

		if (InputInstance == null) {
			InputInstance = new InputForm();
		}
		return InputInstance;

	}

	// Using Page Factory
	@FindBy(linkText = "Input Form Submit")
	public static WebElement INPUTFORM;
	@FindBy(name = "name")
	public static WebElement NAME;
	@FindBy(id = "inputEmail4")
	public static WebElement EMAIL;
	@FindBy(id = "inputPassword4")
	public static WebElement PASSWORD;
	@FindBy(id = "company")
	public static WebElement COMPANY;
	@FindBy(id = "websitename")
	public static WebElement WEBSITE;
	@FindBy(name = "country")
	public static WebElement COUNTRY;
	@FindBy(id = "inputCity")
	public static WebElement CITY;
	@FindBy(id = "inputAddress1")
	public static WebElement ADDRESS1;
	@FindBy(id = "inputAddress2")
	public static WebElement ADDRESS2;
	@FindBy(id = "inputState")
	public static WebElement STATE;
	@FindBy(id = "inputZip")
	public static WebElement ZIPCODE;
	@FindBy(xpath = "//button[text()='Submit']")
	public static WebElement SUBMITBTN;
	@FindBy(xpath = "//p[contains(@class,'success-msg')]")
	public static WebElement VALIDATIONMSG;
	
	
	
	

}