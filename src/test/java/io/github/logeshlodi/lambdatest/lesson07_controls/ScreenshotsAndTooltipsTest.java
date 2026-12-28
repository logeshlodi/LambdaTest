package io.github.logeshlodi.lambdatest.lesson07_controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Base64;

import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import io.github.logeshlodi.lambdatest.support.BaseTest;
import io.github.logeshlodi.lambdatest.support.ControlsSite;

/**
 * Lesson 7: screenshots on purpose (a listener can take one when a test fails) of the
 * window, of one element and as Base64 for a report; and tooltips: a {@code title} attribute is
 * read, a tooltip the page draws appears while the mouse is over the element.
 *
 * <p>Dec 2026 (coverage round): new, on the-internet.herokuapp.com's home page and jQuery UI's
 * tooltip demo.
 */
public class ScreenshotsAndTooltipsTest extends BaseTest {

	private static final byte[] PNG = { (byte) 0x89, 'P', 'N', 'G' };

	@Test(description = "window, element and Base64 screenshots are PNG files")
	public void screenshots() throws IOException {
		WebDriver driver = driver();
		driver.get(ControlsSite.page("https://the-internet.herokuapp.com/", "theinternet/index.html"));
		Path folder = Files.createDirectories(Path.of("target", "screenshots"));

		byte[] window = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
		Files.write(folder.resolve("ScreenshotsAndTooltipsTest-window.png"), window);
		WebElement heading = driver.findElement(By.tagName("h1"));
		byte[] element = heading.getScreenshotAs(OutputType.BYTES);
		Files.write(folder.resolve("ScreenshotsAndTooltipsTest-heading.png"), element);
		String base64 = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);

		assertThat(window).startsWith(PNG);
		assertThat(element).startsWith(PNG);
		assertThat(element.length).isLessThan(window.length);
		assertThat(Base64.getDecoder().decode(base64)).startsWith(PNG);
	}

	@Test(description = "hover shows the tooltip")
	public void tooltip() {
		WebDriver driver = driver();
		driver.get(ControlsSite.page("https://jqueryui.com/resources/demos/tooltip/default.html", "jqueryui/tooltip-default.html"));
		String text = "We ask for your age only for statistical purposes.";
		WebElement age = driver.findElement(By.id("age"));
		assertThat(age.getDomAttribute("title")).isEqualTo(text);

		new Actions(driver).moveToElement(age).perform();
		WebElement tooltip = new WebDriverWait(driver, Duration.ofSeconds(10))
				.until(ExpectedConditions.visibilityOfElementLocated(
						By.xpath("//div[contains(@class,'ui-tooltip-content')][normalize-space()=\"" + text + "\"]")));
		assertThat(tooltip.getText()).isEqualTo(text);
	}
}
