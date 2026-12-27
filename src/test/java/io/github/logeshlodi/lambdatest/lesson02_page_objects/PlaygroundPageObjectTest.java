package io.github.logeshlodi.lambdatest.lesson02_page_objects;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.Test;

import io.github.logeshlodi.lambdatest.pages.ContactDetails;
import io.github.logeshlodi.lambdatest.support.BaseTest;

/**
 * Lesson 2: the same three scenarios as lesson 1, with page objects.
 *
 * <p>These are the {@code TS01}, {@code TS02} and {@code TS03} methods that were commented out in
 * the original class. Each scenario is now its own test with its own browser, so one failure does
 * not hide the other two, and the steps read like the scenario. Locators live in one place per
 * page ({@code io.github.logeshlodi.lambdatest.pages}).
 */
public class PlaygroundPageObjectTest extends BaseTest {

	@Test(groups = "smoke", description = "TS01: the simple form shows the message back")
	public void simpleFormShowsTheMessage() {
		String message = "Welcome to LambdaTest";
		String shown = openPlayground().openSimpleForm().enterMessage(message).show().shownMessage(message);
		assertThat(shown).isEqualTo(message);
	}

	@Test(description = "TS02: the slider that starts at 15 moves to 95")
	public void sliderMovesTo95() {
		assertThat(openPlayground().openSliders().moveTo(95).value()).isEqualTo(95);
	}

	@Test(groups = "smoke", description = "TS03: the filled form says thank you")
	public void inputFormSaysThankYou() {
		String message = openPlayground().openInputForm().fill(ContactDetails.valid().build()).submit().successMessage();
		assertThat(message).isEqualTo("Thanks for contacting us, we will get back to you shortly.");
	}
}
