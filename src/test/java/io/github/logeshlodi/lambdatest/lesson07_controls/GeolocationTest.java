package io.github.logeshlodi.lambdatest.lesson07_controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chromium.HasCdp;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import io.github.logeshlodi.lambdatest.support.BaseTest;
import io.github.logeshlodi.lambdatest.support.ControlsSite;

/**
 * Lesson 7: geolocation. Chrome and Edge take a position through the DevTools protocol
 * ({@link HasCdp}): grant the permission so no prompt blocks the test, then set the position.
 * Firefox gets a small JavaScript stand-in for {@code navigator.geolocation}.
 *
 * <p>Dec 2026 (coverage round): new, on the-internet.herokuapp.com/geolocation.
 */
public class GeolocationTest extends BaseTest {

	@Test(description = "the page shows the position we set")
	public void fakePosition() {
		WebDriver driver = driver();
		driver.get(ControlsSite.page("https://the-internet.herokuapp.com/geolocation", "theinternet/geolocation.html"));
		if (driver instanceof HasCdp devTools) {
			devTools.executeCdpCommand("Browser.grantPermissions", Map.of("permissions", List.of("geolocation")));
			devTools.executeCdpCommand("Emulation.setGeolocationOverride",
					Map.of("latitude", 51.5072, "longitude", -0.1276, "accuracy", 100));
		} else {
			((JavascriptExecutor) driver).executeScript(
					"const position = { coords: { latitude: arguments[0], longitude: arguments[1], accuracy: 100 } };"
							+ "navigator.geolocation.getCurrentPosition = function (success) { success(position); };",
					51.5072, -0.1276);
		}
		driver.findElement(By.xpath("//button[normalize-space()='Where am I?']")).click();
		assertThat(new WebDriverWait(driver, Duration.ofSeconds(10))
				.until(ExpectedConditions.visibilityOfElementLocated(By.id("lat-value"))).getText()).isEqualTo("51.5072");
		assertThat(driver.findElement(By.id("long-value")).getText()).isEqualTo("-0.1276");
	}
}
