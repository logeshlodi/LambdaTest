package io.github.logeshlodi.lambdatest.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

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

	/**
	 * Waits until the page shows {@code expected}, then returns what it shows.
	 *
	 * <p>Dec 2026: on the live playground the page's script can attach to the button a moment
	 * after the button is visible (seen on one live CI run: the click did nothing and
	 * "Your Message:" stayed empty). So the wait is split into short rounds: when a round ends with
	 * nothing shown, the message is typed again if the page cleared it and the button is pressed
	 * again. Pressing it twice is harmless; it only shows the field's text.
	 */
	public String shownMessage(String expected) {
		WebDriverWait round = new WebDriverWait(driver, Duration.ofSeconds(5));
		for (int attempt = 1; ; attempt++) {
			try {
				round.until(ExpectedConditions.textToBePresentInElementLocated(SHOWN_MESSAGE, expected));
				return driver.findElement(SHOWN_MESSAGE).getText();
			} catch (TimeoutException e) {
				if (attempt == 3) {
					throw e;
				}
				if (!expected.equals(visible(MESSAGE_INPUT).getDomProperty("value"))) {
					enterMessage(expected);
				}
				show();
			}
		}
	}
}
