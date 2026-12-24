package com.lodi.lambdatest.t03_waits_assertions;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.assertj.core.api.SoftAssertions;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.FluentWait;
import org.testng.annotations.Test;

import com.lodi.lambdatest.pages.InputFormPage;
import com.lodi.lambdatest.pages.SliderPage;
import com.lodi.lambdatest.support.BaseTest;

/**
 * Lesson 3: waits and assertions.
 *
 * <ul>
 * <li>Explicit waits ({@code WebDriverWait}) are inside the page objects: wait for a condition, not
 * for a fixed time. {@code Thread.sleep} and a global implicit wait are the two things to avoid.</li>
 * <li>{@link FluentWait} waits for any condition you write, with your own polling interval and the
 * exceptions to ignore while it polls.</li>
 * <li>Soft assertions check everything and report all failures together, where a hard assertion
 * stops at the first one.</li>
 * </ul>
 */
public class WaitsAndAssertionsTest extends BaseTest {

	@Test(description = "The browser blocks an empty form and names every required field")
	public void emptyFormIsBlockedWithAMessageForEveryField() {
		InputFormPage form = openPlayground().openInputForm().submit();

		SoftAssertions softly = new SoftAssertions();
		for (By field : new By[] { InputFormPage.NAME, InputFormPage.EMAIL, InputFormPage.PASSWORD, InputFormPage.COMPANY,
				InputFormPage.WEBSITE, InputFormPage.CITY, InputFormPage.ADDRESS1, InputFormPage.ADDRESS2,
				InputFormPage.STATE, InputFormPage.ZIP }) {
			softly.assertThat(form.validationMessage(field)).as("validation message of %s", field).isNotBlank();
		}
		softly.assertThat(form.isSuccessShown()).as("thank-you message").isFalse();
		softly.assertAll();
	}

	@Test(description = "A FluentWait polls until the slider output shows the value")
	public void fluentWaitPollsForACondition() {
		SliderPage sliders = openPlayground().openSliders().moveTo(42);

		Integer value = new FluentWait<WebDriver>(driver())
				.withTimeout(Duration.ofSeconds(5))
				.pollingEvery(Duration.ofMillis(200))
				.ignoring(NoSuchElementException.class)
				.withMessage("slider output never showed 42")
				.until(d -> sliders.value() == 42 ? sliders.value() : null);
		assertThat(value).isEqualTo(42);
	}
}
