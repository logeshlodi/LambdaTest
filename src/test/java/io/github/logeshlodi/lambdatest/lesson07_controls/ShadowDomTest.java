package io.github.logeshlodi.lambdatest.lesson07_controls;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.openqa.selenium.By;
import org.openqa.selenium.InvalidArgumentException;
import org.openqa.selenium.InvalidSelectorException;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import io.github.logeshlodi.lambdatest.support.BaseTest;
import io.github.logeshlodi.lambdatest.support.ControlsSite;

/**
 * Lesson 7: shadow DOM. Elements inside a shadow root are hidden from normal searches. Get the
 * root with {@code getShadowRoot()} and search inside it with CSS selectors (XPath does not work
 * there).
 *
 * <p>Dec 2026 (coverage round): new, on www.selenium.dev/selenium/web/shadowRootPage.html.
 */
public class ShadowDomTest extends BaseTest {

	@Test(description = "click a check box inside a shadow root")
	public void insideAShadowRoot() {
		WebDriver driver = driver();
		driver.get(ControlsSite.page("https://www.selenium.dev/selenium/web/shadowRootPage.html", "seleniumdev/shadowRootPage.html"));
		assertThat(driver.findElements(By.cssSelector("custom-checkbox-element input"))).isEmpty();

		SearchContext root = driver.findElement(By.tagName("custom-checkbox-element")).getShadowRoot();
		WebElement checkbox = root.findElement(By.cssSelector("input[type='checkbox']"));
		checkbox.click();
		assertThat(checkbox.isSelected()).isTrue();

		assertThatThrownBy(() -> root.findElement(By.xpath(".//input")))
				.isInstanceOfAny(InvalidArgumentException.class, InvalidSelectorException.class);
	}
}
