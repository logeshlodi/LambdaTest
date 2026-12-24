package com.lodi.lambdatest.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** "Simple Form Demo": type a message, press the button, read the message back. */
public class SimpleFormPage extends BasePage {

	// The live page has two elements with id "user-message" (the input and a div around the
	// answer), so the CSS selector names the input.
	private static final By MESSAGE_INPUT = By.cssSelector("input#user-message");
	private static final By SHOW_BUTTON = By.id("showInput");
	private static final By SHOWN_MESSAGE = By.id("message");

	public SimpleFormPage(WebDriver driver) {
		super(driver);
	}

	public SimpleFormPage enterMessage(String message) {
		type(MESSAGE_INPUT, message);
		return this;
	}

	public SimpleFormPage show() {
		clickable(SHOW_BUTTON).click();
		return this;
	}

	/** Waits until the page shows {@code expected}, then returns what it shows. */
	public String shownMessage(String expected) {
		wait.until(ExpectedConditions.textToBePresentInElementLocated(SHOWN_MESSAGE, expected));
		return driver.findElement(SHOWN_MESSAGE).getText();
	}
}
