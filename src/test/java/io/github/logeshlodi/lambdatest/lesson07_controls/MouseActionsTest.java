package io.github.logeshlodi.lambdatest.lesson07_controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import io.github.logeshlodi.lambdatest.support.BaseTest;
import io.github.logeshlodi.lambdatest.support.ControlsSite;

/**
 * Lesson 7: mouse actions with {@link Actions}: double click, right click, hover, drag and drop,
 * a hover menu and a right click that opens the site's own menu. Build the steps, then
 * {@code perform()}.
 *
 * <p>Dec 2026 (coverage round): new, on www.selenium.dev/selenium/web/mouse_interaction.html (the
 * Selenium documentation's mouse page) and the-internet.herokuapp.com/hovers and /context_menu.
 */
public class MouseActionsTest extends BaseTest {

	private static final String MOUSE_PAGE = "https://www.selenium.dev/selenium/web/mouse_interaction.html";

	@Test(description = "double click, right click, hover, drag and drop")
	public void actions() {
		WebDriver driver = driver();
		driver.get(ControlsSite.page(MOUSE_PAGE, "seleniumdev/mouse_interaction.html"));
		WebElement clickable = driver.findElement(By.id("clickable"));

		new Actions(driver).doubleClick(clickable).perform();
		assertThat(driver.findElement(By.id("click-status")).getText()).isEqualTo("double-clicked");
		new Actions(driver).contextClick(clickable).perform();
		assertThat(driver.findElement(By.id("click-status")).getText()).isEqualTo("context-clicked");
		new Actions(driver).moveToElement(driver.findElement(By.id("hover"))).perform();
		assertThat(driver.findElement(By.id("move-status")).getText()).isEqualTo("hovered");
		new Actions(driver).dragAndDrop(driver.findElement(By.id("draggable")), driver.findElement(By.id("droppable"))).perform();
		assertThat(driver.findElement(By.id("drop-status")).getText()).isEqualTo("dropped");
	}

	@Test(description = "hover shows a hidden caption")
	public void hoverMenu() {
		WebDriver driver = driver();
		driver.get(ControlsSite.page("https://the-internet.herokuapp.com/hovers", "theinternet/hovers.html"));
		List<WebElement> figures = driver.findElements(By.cssSelector(".figure"));
		WebElement caption = figures.get(1).findElement(By.cssSelector(".figcaption h5"));
		assertThat(caption.isDisplayed()).isFalse();

		new Actions(driver).moveToElement(figures.get(1)).perform();
		new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.visibilityOf(caption));
		assertThat(caption.getText()).isEqualTo("name: user2");
	}

	@Test(description = "a right click opens the site's own menu")
	public void contextMenu() {
		WebDriver driver = driver();
		driver.get(ControlsSite.page("https://the-internet.herokuapp.com/context_menu", "theinternet/context_menu.html"));
		new Actions(driver).contextClick(driver.findElement(By.id("hot-spot"))).perform();
		Alert alert = new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.alertIsPresent());
		assertThat(alert.getText()).isEqualTo("You selected a context menu");
		alert.accept();
	}
}
