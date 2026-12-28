package io.github.logeshlodi.lambdatest.pages;

import java.time.Duration;

import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.lambdatest.config.FrameworkConfig;

/**
 * The "Simple Form Demo" page written the PageFactory way: {@code @FindBy} fields filled by
 * {@link PageFactory#initElements(WebDriver, Object)}.
 *
 * <p>Restored from the old version. The original {@code SimpleFormDemo} page object used
 * {@code @FindBy} too, but kept the elements in {@code static} fields behind a singleton, which
 * breaks when tests run in parallel or the page reloads. Here the fields belong to the page
 * object, so every test (and every thread) has its own. {@link SimpleFormPage} is the same page
 * with {@code By} locators; compare the two.
 *
 * <p>How PageFactory works: {@code initElements} puts a proxy in every {@code @FindBy} field. The
 * proxy looks the element up each time a method is called on it (lazy lookup), so the field
 * never holds a stale element.
 */
public class SimpleFormFactoryPage {

	private final WebDriver driver;
	private final WebDriverWait wait;

	@FindBy(linkText = "Simple Form Demo")
	private WebElement simpleFormLink;

	// The live page has two elements with id "user-message", so the CSS selector names the input.
	@FindBy(css = "input#user-message")
	private WebElement messageInput;

	@FindBy(id = "showInput")
	private WebElement showButton;

	@FindBy(id = "message")
	private WebElement shownMessage;

	public SimpleFormFactoryPage(WebDriver driver) {
		this.driver = driver;
		this.wait = new WebDriverWait(driver, FrameworkConfig.waitTimeout());
		PageFactory.initElements(driver, this);
	}

	/** Starts on the playground's home page and clicks the "Simple Form Demo" link. */
	public SimpleFormFactoryPage openFromHome() {
		wait.until(ExpectedConditions.elementToBeClickable(simpleFormLink)).click();
		return this;
	}

	public SimpleFormFactoryPage enterMessage(String message) {
		wait.until(ExpectedConditions.visibilityOf(messageInput)).clear();
		messageInput.sendKeys(message);
		return this;
	}

	public SimpleFormFactoryPage show() {
		wait.until(ExpectedConditions.elementToBeClickable(showButton)).click();
		return this;
	}

	/**
	 * Waits until the page shows {@code expected} and returns what it shows. On the live site the
	 * button can be pressed before the page's script is ready, so a round that shows nothing
	 * presses it again (at most three rounds), as {@link SimpleFormPage#shownMessage} does.
	 */
	public String shownMessage(String expected) {
		WebDriverWait round = new WebDriverWait(driver, Duration.ofSeconds(5));
		for (int attempt = 1; ; attempt++) {
			try {
				round.until(ExpectedConditions.textToBePresentInElement(shownMessage, expected));
				return shownMessage.getText();
			} catch (TimeoutException e) {
				if (attempt == 3) {
					throw e;
				}
				if (!expected.equals(messageInput.getDomProperty("value"))) {
					enterMessage(expected);
				}
				show();
			}
		}
	}
}
