package io.github.logeshlodi.lambdatest.lesson07_controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import io.github.logeshlodi.lambdatest.support.BaseTest;
import io.github.logeshlodi.lambdatest.support.ControlsSite;

/**
 * Lesson 7: elements that disappear, come back or become enabled, each after a few seconds.
 * Explicit waits for invisibility, visibility, clickability and text. Waiting for new content is
 * in lesson 3.
 *
 * <p>Dec 2026 (coverage round): new, on the-internet.herokuapp.com/dynamic_controls.
 */
public class DynamicElementsTest extends BaseTest {

	private static final String PAGE = "https://the-internet.herokuapp.com/dynamic_controls";

	@Test(description = "a check box disappears and comes back")
	public void disappearAndReturn() {
		WebDriver driver = driver();
		driver.get(ControlsSite.page(PAGE, "theinternet/dynamic_controls.html"));
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
		By checkbox = By.id("checkbox");
		By button = By.cssSelector("#checkbox-example button");

		driver.findElement(button).click();
		wait.until(ExpectedConditions.invisibilityOfElementLocated(checkbox));
		wait.until(ExpectedConditions.textToBe(By.id("message"), "It's gone!"));
		wait.until(ExpectedConditions.textToBe(button, "Add"));
		driver.findElement(button).click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(checkbox));
		wait.until(ExpectedConditions.textToBe(By.id("message"), "It's back!"));
	}

	@Test(description = "a field becomes enabled")
	public void becomesEnabled() {
		WebDriver driver = driver();
		driver.get(ControlsSite.page(PAGE, "theinternet/dynamic_controls.html"));
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
		WebElement field = driver.findElement(By.cssSelector("#input-example input"));
		assertThat(field.isEnabled()).isFalse();

		driver.findElement(By.cssSelector("#input-example button")).click();
		wait.until(ExpectedConditions.elementToBeClickable(field)).sendKeys("now I can type");
		assertThat(field.getDomProperty("value")).isEqualTo("now I can type");
	}
}
