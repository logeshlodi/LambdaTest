package com.lodi.lambdatest.offline;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;

import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.lodi.lambdatest.config.LambdaTestCredentials;
import com.lodi.lambdatest.driver.BrowserOptions;
import com.lodi.lambdatest.driver.BrowserSpec;
import com.lodi.lambdatest.driver.LambdaTestOptions;

public class CapabilitiesTest {

	private static final LambdaTestCredentials CREDENTIALS = new LambdaTestCredentials("learner", "fake-key");

	@DataProvider
	public Object[][] cloudBrowsers() {
		return new Object[][] { { "Chrome", "chrome" }, { "MicrosoftEdge", "MicrosoftEdge" }, { "Firefox", "firefox" },
				{ "Safari", "safari" } };
	}

	@Test(dataProvider = "cloudBrowsers")
	public void cloudOptionsUseTheW3cBrowserName(String browser, String w3cName) {
		MutableCapabilities caps = LambdaTestOptions.build(new BrowserSpec(browser, "latest", "Windows 11"), CREDENTIALS,
				"build", "name", false, null);
		assertThat(caps.getBrowserName()).isEqualTo(w3cName);
		assertThat(caps.getCapability("browserVersion")).isEqualTo("latest");
	}

	@Test
	@SuppressWarnings("unchecked")
	public void lambdaTestSettingsGoInLtOptions() {
		MutableCapabilities caps = LambdaTestOptions.build(new BrowserSpec("Chrome", "latest", "macOS Sonoma"), CREDENTIALS,
				"My build", "My test", false, null);
		Map<String, Object> lt = (Map<String, Object>) caps.getCapability(LambdaTestOptions.OPTIONS_KEY);
		assertThat(lt).containsEntry("username", "learner").containsEntry("accessKey", "fake-key")
				.containsEntry("platformName", "macOS Sonoma").containsEntry("build", "My build")
				.containsEntry("name", "My test").containsEntry("w3c", true).doesNotContainKey("tunnel");
		// Nothing LambdaTest-specific at the top level, where Selenium 3 used to put it.
		assertThat(caps.asMap()).doesNotContainKeys("username", "accessKey", "build", "platform");
	}

	@Test
	@SuppressWarnings("unchecked")
	public void tunnelIsAddedOnlyWhenAskedFor() {
		MutableCapabilities caps = LambdaTestOptions.build(BrowserSpec.of("Chrome"), CREDENTIALS, "b", "n", true,
				"my-tunnel");
		Map<String, Object> lt = (Map<String, Object>) caps.getCapability(LambdaTestOptions.OPTIONS_KEY);
		assertThat(lt).containsEntry("tunnel", true).containsEntry("tunnelName", "my-tunnel");
	}

	@Test
	public void browserSpecFillsBlanksWithDefaults() {
		assertThat(new BrowserSpec(" ", null, "")).isEqualTo(new BrowserSpec("Chrome", "latest", "Windows 11"));
	}

	@Test
	public void headlessAddsTheBrowsersOwnArguments() {
		assertThat(((ChromeOptions) BrowserOptions.local("chrome", true)).asMap().toString()).contains("--headless=new");
		assertThat(((FirefoxOptions) BrowserOptions.local("Firefox", true)).asMap().toString()).contains("-headless");
		assertThat(BrowserOptions.local("chrome", false).asMap().toString()).doesNotContain("headless");
	}

	@Test
	public void unknownBrowsersFailWithAClearMessage() {
		assertThatThrownBy(() -> BrowserOptions.local("opera", false)).hasMessageContaining("chrome, firefox or edge");
		assertThatThrownBy(() -> BrowserOptions.cloud("ie")).hasMessageContaining("Safari");
	}
}
