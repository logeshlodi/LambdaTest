package io.github.logeshlodi.lambdatest.lesson04_data_driven;

import static org.assertj.core.api.Assertions.assertThat;

import org.openqa.selenium.By;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.github.logeshlodi.lambdatest.pages.ContactDetails;
import io.github.logeshlodi.lambdatest.pages.InputFormPage;
import io.github.logeshlodi.lambdatest.support.BaseTest;

/**
 * Lesson 4: data-driven tests with a TestNG {@code @DataProvider}.
 *
 * <p>One test method, one row per case. The builder in {@link ContactDetails} starts from valid
 * data and changes only the field that the row is about, so each row says exactly what it tests.
 */
public class InputFormDataDrivenTest extends BaseTest {

	@DataProvider(name = "invalidForms")
	public Object[][] invalidForms() {
		return new Object[][] {
				{ "missing name", ContactDetails.valid().name(null).build(), InputFormPage.NAME },
				{ "email without @", ContactDetails.valid().email("test.user.example.com").build(), InputFormPage.EMAIL },
				{ "missing password", ContactDetails.valid().password(null).build(), InputFormPage.PASSWORD },
				{ "missing zip code", ContactDetails.valid().zip(null).build(), InputFormPage.ZIP }, };
	}

	@Test(dataProvider = "invalidForms", description = "Each invalid form is blocked at the field that is wrong")
	public void invalidFormIsBlocked(String caseName, ContactDetails details, By wrongField) {
		InputFormPage form = openPlayground().openInputForm().fill(details).submit();
		assertThat(form.validationMessage(wrongField)).as(caseName).isNotBlank();
		assertThat(form.isSuccessShown()).as(caseName).isFalse();
	}

	@DataProvider(name = "validMessages")
	public Object[][] validMessages() {
		return new Object[][] { { "Welcome to LambdaTest" }, { "Selenium 4 with TestNG" }, { "1234567890" } };
	}

	@Test(dataProvider = "validMessages", groups = "smoke", description = "The simple form shows any message back")
	public void simpleFormShowsAnyMessage(String message) {
		assertThat(openPlayground().openSimpleForm().enterMessage(message).show().shownMessage(message)).isEqualTo(message);
	}
}
