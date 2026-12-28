package io.github.logeshlodi.lambdatest.lesson07_controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import io.github.logeshlodi.lambdatest.support.BaseTest;
import io.github.logeshlodi.lambdatest.support.ControlsSite;

/**
 * Lesson 7: frames. An element inside a frame can't be found until you switch into it:
 * {@code frame(...)} goes down a level (by name, index or element), {@code parentFrame()} up one,
 * {@code defaultContent()} back to the top page.
 *
 * <p>Dec 2026 (coverage round): new, on the-internet.herokuapp.com/nested_frames and
 * www.selenium.dev/selenium/web/iframes.html (a form inside an iframe).
 */
public class FramesTest extends BaseTest {

	@Test(description = "nested frames: down, up and across")
	public void nestedFrames() {
		WebDriver driver = driver();
		driver.get(ControlsSite.page("https://the-internet.herokuapp.com/nested_frames", "theinternet/nested_frames.html"));

		driver.switchTo().frame("frame-top").switchTo().frame("frame-middle");
		assertThat(driver.findElement(By.id("content")).getText()).isEqualTo("MIDDLE");
		driver.switchTo().parentFrame().switchTo().frame("frame-left");
		assertThat(driver.findElement(By.tagName("body")).getText()).isEqualTo("LEFT");
		driver.switchTo().defaultContent().switchTo().frame("frame-bottom");
		assertThat(driver.findElement(By.tagName("body")).getText()).isEqualTo("BOTTOM");
		driver.switchTo().defaultContent().switchTo().frame(0).switchTo().frame(2);
		assertThat(driver.findElement(By.tagName("body")).getText()).isEqualTo("RIGHT");
	}

	@Test(description = "fill and send a form inside an iframe")
	public void formInsideAnIframe() {
		WebDriver driver = driver();
		driver.get(ControlsSite.page("https://www.selenium.dev/selenium/web/iframes.html", "seleniumdev/iframes.html"));
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt("iframe1"));
		driver.findElement(By.id("email")).sendKeys("learner@example.com");
		driver.findElement(By.id("age")).sendKeys("30");
		driver.findElement(By.id("submitButton")).click();
		// getTitle() is always the top page's title, so ask the frame's own document.
		wait.until(browser -> "We Arrive Here".equals(((JavascriptExecutor) browser).executeScript("return document.title")));

		driver.switchTo().defaultContent();
		assertThat(driver.findElement(By.id("iframe_page_heading")).getText()).isEqualTo("This is the heading");
	}
}
