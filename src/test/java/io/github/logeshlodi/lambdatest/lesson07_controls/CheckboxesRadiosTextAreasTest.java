package io.github.logeshlodi.lambdatest.lesson07_controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.Platform;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import io.github.logeshlodi.lambdatest.support.BaseTest;
import io.github.logeshlodi.lambdatest.support.ControlsSite;

/**
 * Lesson 7: check boxes, radio buttons and text areas. {@code isSelected()} reads the state,
 * {@code click()} changes it, {@code isEnabled()} tells whether a user could.
 *
 * <p>Dec 2026 (coverage round): new, on www.selenium.dev/selenium/web/formPage.html.
 */
public class CheckboxesRadiosTextAreasTest extends BaseTest {

	private static final String FORM_PAGE = "https://www.selenium.dev/selenium/web/formPage.html";

	@Test(description = "check boxes toggle with a click")
	public void checkboxes() {
		WebDriver driver = driver();
		driver.get(ControlsSite.page(FORM_PAGE, "seleniumdev/formPage.html"));
		WebElement unchecked = driver.findElement(By.id("checky"));
		WebElement checked = driver.findElement(By.id("checkedchecky"));

		assertThat(unchecked.isSelected()).isFalse();
		assertThat(checked.isSelected()).isTrue();
		unchecked.click();
		checked.click();
		assertThat(unchecked.isSelected()).isTrue();
		assertThat(checked.isSelected()).isFalse();
		assertThat(driver.findElement(By.id("disabledchecky")).isEnabled()).isFalse();
	}

	@Test(description = "choosing a radio button clears the others in its group")
	public void radioButtons() {
		WebDriver driver = driver();
		driver.get(ControlsSite.page(FORM_PAGE, "seleniumdev/formPage.html"));
		List<WebElement> snacks = driver.findElements(By.name("snack"));

		assertThat(selected(snacks)).isEqualTo("cheese and peas");
		driver.findElement(By.id("peas")).click();
		assertThat(selected(snacks)).isEqualTo("peas");
		assertThat(driver.findElement(By.id("nothing")).isEnabled()).isFalse();
	}

	private static String selected(List<WebElement> group) {
		return group.stream().filter(WebElement::isSelected).map(radio -> radio.getDomAttribute("value"))
				.findFirst().orElse("none");
	}

	@Test(description = "a text area keeps line breaks; select all replaces its text")
	public void textAreas() {
		WebDriver driver = driver();
		driver.get(ControlsSite.page(FORM_PAGE, "seleniumdev/formPage.html"));
		WebElement withText = driver.findElement(By.id("withText"));
		assertThat(withText.getDomProperty("value")).isEqualTo("Example text");

		WebElement empty = driver.findElement(By.id("emptyTextArea"));
		empty.sendKeys("Line one\nLine two");
		assertThat(empty.getDomProperty("value")).isEqualTo("Line one\nLine two");

		Keys selectAll = Platform.getCurrent().is(Platform.MAC) ? Keys.COMMAND : Keys.CONTROL;
		empty.sendKeys(Keys.chord(selectAll, "a"));   // a chord, then let go of the keys
		empty.sendKeys("final text");
		assertThat(empty.getDomProperty("value")).isEqualTo("final text");
	}
}
