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
 * Lesson 7: a date picker drawn as a table: open it, find the day's cell inside the calendar
 * ({@code .//} searches inside an element, {@code //} the whole page), click it, read the field.
 *
 * <p>Dec 2026 (coverage round): new, on jQuery UI's date picker demo.
 */
public class DatePickerTest extends BaseTest {

	@Test(description = "pick the 11th of the shown month")
	public void pickADay() {
		WebDriver driver = driver();
		driver.get(ControlsSite.page("https://jqueryui.com/resources/demos/datepicker/default.html", "jqueryui/datepicker-default.html"));
		driver.findElement(By.id("datepicker")).click();

		WebElement calendar = new WebDriverWait(driver, Duration.ofSeconds(10))
				.until(ExpectedConditions.visibilityOfElementLocated(By.className("ui-datepicker-calendar")));
		calendar.findElement(By.xpath(".//td/a[text()='11']")).click();

		assertThat(driver.findElement(By.id("datepicker")).getDomProperty("value")).matches("\\d{2}/11/\\d{4}");
	}
}
