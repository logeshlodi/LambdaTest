package io.github.logeshlodi.lambdatest.lesson07_controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import io.github.logeshlodi.lambdatest.support.BaseTest;
import io.github.logeshlodi.lambdatest.support.ControlsSite;

/**
 * Lesson 7: drop-downs. A real {@code <select>} is driven with {@link Select} (by visible text,
 * value or index; a multi-select can also deselect). A custom drop-down drawn by JavaScript over
 * a hidden {@code <select>} (jQuery UI, React-Select, Material UI) is clicked like a user would.
 *
 * <p>Dec 2026 (coverage round): new, on www.selenium.dev/selenium/web/formPage.html (several
 * selects and a multi-select) and jQuery UI's selectmenu demo.
 */
public class DropdownsTest extends BaseTest {

	private static final String FORM_PAGE = "https://www.selenium.dev/selenium/web/formPage.html";

	@Test(description = "a single select, by text, value and index")
	public void singleSelect() {
		WebDriver driver = driver();
		driver.get(ControlsSite.page(FORM_PAGE, "seleniumdev/formPage.html"));
		Select numbers = new Select(driver.findElement(By.name("selectomatic")));

		assertThat(numbers.getOptions()).hasSize(4);
		assertThat(numbers.isMultiple()).isFalse();
		numbers.selectByVisibleText("Four");
		assertThat(numbers.getFirstSelectedOption().getText()).isEqualTo("Four");
		numbers.selectByValue("two");
		assertThat(numbers.getFirstSelectedOption().getText()).isEqualTo("Two");
		numbers.selectByIndex(0);
		assertThat(numbers.getFirstSelectedOption().getText()).isEqualTo("One");
	}

	@Test(description = "a multi-select: choose several, then deselect")
	public void multiSelect() {
		WebDriver driver = driver();
		driver.get(ControlsSite.page(FORM_PAGE, "seleniumdev/formPage.html"));
		Select breakfast = new Select(driver.findElement(By.id("multi")));

		assertThat(breakfast.isMultiple()).isTrue();
		assertThat(breakfast.getAllSelectedOptions()).extracting(WebElement::getText).containsExactly("Eggs", "Sausages");
		breakfast.deselectAll();
		breakfast.selectByVisibleText("Ham");
		breakfast.selectByValue("onion gravy");
		assertThat(breakfast.getAllSelectedOptions()).extracting(WebElement::getText).containsExactly("Ham", "Onion gravy");
		breakfast.deselectByVisibleText("Ham");
		assertThat(breakfast.getAllSelectedOptions()).extracting(WebElement::getText).containsExactly("Onion gravy");
	}

	@Test(description = "a custom drop-down: click it open, click the option")
	public void customDropdown() {
		WebDriver driver = driver();
		driver.get(ControlsSite.page("https://jqueryui.com/resources/demos/selectmenu/default.html", "jqueryui/selectmenu-default.html"));
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		WebElement speed = wait.until(ExpectedConditions.elementToBeClickable(By.id("speed-button")));
		assertThat(speed.getText()).isEqualTo("Medium");
		speed.click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(
				By.xpath("//ul[@id='speed-menu']//div[normalize-space()='Fast']"))).click();

		assertThat(speed.getText()).isEqualTo("Fast");
		// The hidden <select> follows. getText() of a hidden element is "", so read its value.
		assertThat(driver.findElement(By.id("speed")).getDomProperty("value")).isEqualTo("Fast");
	}
}
