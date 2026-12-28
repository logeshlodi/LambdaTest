package io.github.logeshlodi.lambdatest.lesson07_controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import io.github.logeshlodi.lambdatest.support.BaseTest;
import io.github.logeshlodi.lambdatest.support.ControlsSite;

/**
 * Lesson 7: browser dialogs (alert, confirm, prompt) through {@code switchTo().alert()}, and a
 * modal window, which is part of the page and is found like any other element.
 *
 * <p>Dec 2026 (coverage round): new, on the-internet.herokuapp.com/javascript_alerts and /entry_ad.
 */
public class AlertsAndModalsTest extends BaseTest {

	@Test(description = "accept an alert, dismiss a confirm, type into a prompt")
	public void browserDialogs() {
		WebDriver driver = driver();
		driver.get(ControlsSite.page("https://the-internet.herokuapp.com/javascript_alerts", "theinternet/javascript_alerts.html"));
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		By result = By.id("result");

		driver.findElement(By.xpath("//button[text()='Click for JS Alert']")).click();
		Alert alert = wait.until(ExpectedConditions.alertIsPresent());
		assertThat(alert.getText()).isEqualTo("I am a JS Alert");
		alert.accept();
		assertThat(driver.findElement(result).getText()).isEqualTo("You successfully clicked an alert");

		driver.findElement(By.xpath("//button[text()='Click for JS Confirm']")).click();
		wait.until(ExpectedConditions.alertIsPresent()).dismiss();
		assertThat(driver.findElement(result).getText()).isEqualTo("You clicked: Cancel");

		driver.findElement(By.xpath("//button[text()='Click for JS Prompt']")).click();
		Alert prompt = wait.until(ExpectedConditions.alertIsPresent());
		prompt.sendKeys("TestNG");
		prompt.accept();
		assertThat(driver.findElement(result).getText()).isEqualTo("You entered: TestNG");
	}

	@Test(description = "close a modal window that is part of the page")
	public void modalWindow() {
		WebDriver driver = driver();
		driver.get(ControlsSite.page("https://the-internet.herokuapp.com/entry_ad", "theinternet/entry_ad.html"));
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		WebElement modal = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("modal")));
		assertThat(modal.findElement(By.tagName("h3")).getText()).isEqualToIgnoringCase("This is a modal window");

		// The window grows in with an animation, so an early click can miss: click until it is gone.
		By close = By.xpath("//div[@id='modal']//div[@class='modal-footer']/p[text()='Close']");
		wait.ignoring(ElementClickInterceptedException.class).ignoring(ElementNotInteractableException.class)
				.until(browser -> {
					if (modal.isDisplayed()) {
						browser.findElement(close).click();
					}
					return !modal.isDisplayed();
				});
		assertThat(modal.isDisplayed()).isFalse();
	}
}
