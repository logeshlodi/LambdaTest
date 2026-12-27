package io.github.logeshlodi.lambdatest.offline;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.reflect.Proxy;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.SkipException;
import org.testng.annotations.Test;

import io.github.logeshlodi.lambdatest.driver.LiveSiteCheck;

public class LiveSiteCheckTest {

	/** A WebDriver stand-in that only answers getTitle, getCurrentUrl and the body's text. */
	private static WebDriver page(String title, String bodyText) {
		WebElement body = (WebElement) Proxy.newProxyInstance(WebElement.class.getClassLoader(),
				new Class<?>[] { WebElement.class }, (p, m, a) -> m.getName().equals("getText") ? bodyText : null);
		return (WebDriver) Proxy.newProxyInstance(WebDriver.class.getClassLoader(), new Class<?>[] { WebDriver.class },
				(p, m, a) -> switch (m.getName()) {
				case "getTitle" -> title;
				case "getCurrentUrl" -> "https://example.com/page";
				case "findElement" -> body;
				default -> null;
				});
	}

	@Test
	public void aCloudflareCheckSkipsTheTest() {
		WebDriver driver = page("Just a moment...", "Performing security verification");
		assertThat(LiveSiteCheck.isBotCheck(driver)).isTrue();
		assertThatThrownBy(() -> LiveSiteCheck.skipIfBotCheck(driver)).isInstanceOf(SkipException.class)
				.hasMessageContaining("bot check");
	}

	@Test
	public void aNormalPageIsLeftAlone() {
		WebDriver driver = page("Selenium Grid Online", "Simple Form Demo Drag & Drop Sliders");
		assertThat(LiveSiteCheck.isBotCheck(driver)).isFalse();
		LiveSiteCheck.skipIfBotCheck(driver);
	}
}
