package io.github.logeshlodi.lambdatest.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.lambdatest.config.FrameworkConfig;

/**
 * What every page object shares: the driver and one explicit wait.
 *
 * <p>The old page objects kept their {@code WebElement}s in {@code static} fields behind a singleton.
 * That breaks as soon as two tests run at the same time (they share one element from one browser)
 * and after any page reload (the element goes stale). Here each page object is a normal object
 * that holds its driver, and locators are {@link By} values that are looked up when used.
 */
public abstract class BasePage {

	protected final WebDriver driver;
	protected final WebDriverWait wait;

	protected BasePage(WebDriver driver) {
		this.driver = driver;
		this.wait = new WebDriverWait(driver, FrameworkConfig.waitTimeout());
	}

	protected WebElement visible(By locator) {
		return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
	}

	protected WebElement clickable(By locator) {
		return wait.until(ExpectedConditions.elementToBeClickable(locator));
	}

	protected void type(By locator, String text) {
		WebElement field = visible(locator);
		field.clear();
		field.sendKeys(text);
	}
}
