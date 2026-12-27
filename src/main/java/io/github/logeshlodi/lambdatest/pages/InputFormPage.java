package io.github.logeshlodi.lambdatest.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

/** "Input Form Submit": a form whose fields the browser itself checks (HTML5 required, type=email). */
public class InputFormPage extends BasePage {

	public static final By NAME = By.name("name");
	public static final By EMAIL = By.id("inputEmail4");
	public static final By PASSWORD = By.id("inputPassword4");
	public static final By COMPANY = By.id("company");
	public static final By WEBSITE = By.id("websitename");
	public static final By COUNTRY = By.name("country");
	public static final By CITY = By.id("inputCity");
	public static final By ADDRESS1 = By.id("inputAddress1");
	public static final By ADDRESS2 = By.id("inputAddress2");
	public static final By STATE = By.id("inputState");
	public static final By ZIP = By.id("inputZip");
	private static final By SUBMIT = By.xpath("//button[normalize-space()='Submit']");
	private static final By SUCCESS = By.cssSelector("p.success-msg");

	public InputFormPage(WebDriver driver) {
		super(driver);
	}

	public InputFormPage fill(ContactDetails details) {
		typeIfGiven(NAME, details.name());
		typeIfGiven(EMAIL, details.email());
		typeIfGiven(PASSWORD, details.password());
		typeIfGiven(COMPANY, details.company());
		typeIfGiven(WEBSITE, details.website());
		if (details.country() != null) {
			new Select(visible(COUNTRY)).selectByVisibleText(details.country());
		}
		typeIfGiven(CITY, details.city());
		typeIfGiven(ADDRESS1, details.address1());
		typeIfGiven(ADDRESS2, details.address2());
		typeIfGiven(STATE, details.state());
		typeIfGiven(ZIP, details.zip());
		return this;
	}

	public InputFormPage submit() {
		clickable(SUBMIT).click();
		return this;
	}

	/** The browser's own message for a field that fails its check, or "" when the field is valid. */
	public String validationMessage(By field) {
		return visible(field).getDomProperty("validationMessage");
	}

	public boolean isSuccessShown() {
		return !driver.findElements(SUCCESS).isEmpty() && driver.findElement(SUCCESS).isDisplayed();
	}

	public String successMessage() {
		return wait.until(ExpectedConditions.visibilityOfElementLocated(SUCCESS)).getText();
	}

	private void typeIfGiven(By field, String value) {
		if (value != null) {
			type(field, value);
		}
	}
}
