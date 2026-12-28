package io.github.logeshlodi.lambdatest.lesson02_page_objects;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.Test;

import io.github.logeshlodi.lambdatest.pages.SimpleFormFactoryPage;
import io.github.logeshlodi.lambdatest.support.BaseTest;

/**
 * Lesson 2b: TS01 again, with a PageFactory page object ({@code @FindBy} fields).
 *
 * <p>Restored from the old version, whose {@code TS01} method used
 * {@code PageFactory.initElements} with the {@code SimpleFormDemo} page. Lesson 2's
 * {@link PlaygroundPageObjectTest} does the same scenario with {@code By} locators; both styles
 * are common in real projects.
 */
public class PlaygroundPageFactoryTest extends BaseTest {

	@Test(description = "TS01 with PageFactory: the simple form shows the message back")
	public void simpleFormShowsTheMessageWithPageFactory() {
		openPlayground();
		String message = "Welcome to LambdaTest";
		String shown = new SimpleFormFactoryPage(driver()).openFromHome().enterMessage(message).show()
				.shownMessage(message);
		assertThat(shown).isEqualTo(message);
	}
}
