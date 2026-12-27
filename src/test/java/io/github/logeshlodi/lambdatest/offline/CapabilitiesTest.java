package io.github.logeshlodi.lambdatest.offline;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;

import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.github.logeshlodi.lambdatest.config.LambdaTestCredentials;
import io.github.logeshlodi.lambdatest.driver.BrowserOptionsFactory;
import io.github.logeshlodi.lambdatest.driver.BrowserSpec;
import io.github.logeshlodi.lambdatest.driver.LambdaTestOptionsFactory;

public class CapabilitiesTest {

	private static final LambdaTestCredentials CREDENTIALS = new LambdaTestCredentials("learner", "fake-key");

	@DataProvider
	public Object[][] cloudBrowsers() {
		return new Object[][] { { "Chrome", "chrome" }, { "MicrosoftEdge", "MicrosoftEdge" }, { "Firefox", "firefox" },
				{ "Safari", "safari" } };
	}

	@Test(dataProvider = "cloudBrowsers")
	public void cloudOptionsUseTheW3cBrowserName(String browser, String w3cName) {
		MutableCapabilities capabilities = LambdaTestOptionsFactory.build(new BrowserSpec(browser, "latest", "Windows 11"), CREDENTIALS,
				"build", "name", false, null);
		assertThat(capabilities.getBrowserName()).isEqualTo(w3cName);
		assertThat(capabilities.getCapability("browserVersion")).isEqualTo("latest");
	}

	@Test
	@SuppressWarnings("unchecked")
	public void lambdaTestSettingsGoInLtOptions() {
		MutableCapabilities capabilities = LambdaTestOptionsFactory.build(new BrowserSpec("Chrome", "latest", "macOS Sonoma"), CREDENTIALS,
				"My build", "My test", false, null);
		Map<String, Object> lambdaTestOptions = (Map<String, Object>) capabilities.getCapability(LambdaTestOptionsFactory.OPTIONS_KEY);
		assertThat(lambdaTestOptions).containsEntry("username", "learner").containsEntry("accessKey", "fake-key")
				.containsEntry("platformName", "macOS Sonoma").containsEntry("build", "My build")
				.containsEntry("name", "My test").containsEntry("w3c", true).doesNotContainKey("tunnel");
		// Nothing LambdaTest-specific at the top level, where Selenium 3 used to put it.
		assertThat(capabilities.asMap()).doesNotContainKeys("username", "accessKey", "build", "platform");
	}

	@Test
	@SuppressWarnings("unchecked")
	public void tunnelIsAddedOnlyWhenAskedFor() {
		MutableCapabilities capabilities = LambdaTestOptionsFactory.build(BrowserSpec.of("Chrome"), CREDENTIALS, "b", "n", true,
				"my-tunnel");
		Map<String, Object> lambdaTestOptions = (Map<String, Object>) capabilities.getCapability(LambdaTestOptionsFactory.OPTIONS_KEY);
		assertThat(lambdaTestOptions).containsEntry("tunnel", true).containsEntry("tunnelName", "my-tunnel");
	}

	@Test
	public void browserSpecFillsBlanksWithDefaults() {
		assertThat(new BrowserSpec(" ", null, "")).isEqualTo(new BrowserSpec("Chrome", "latest", "Windows 11"));
	}

	@Test
	public void headlessAddsTheBrowsersOwnArguments() {
		assertThat(((ChromeOptions) BrowserOptionsFactory.local("chrome", true)).asMap().toString()).contains("--headless=new");
		assertThat(((FirefoxOptions) BrowserOptionsFactory.local("Firefox", true)).asMap().toString()).contains("-headless");
		assertThat(BrowserOptionsFactory.local("chrome", false).asMap().toString()).doesNotContain("headless");
	}

	@Test
	public void unknownBrowsersFailWithAClearMessage() {
		assertThatThrownBy(() -> BrowserOptionsFactory.local("opera", false)).hasMessageContaining("chrome, firefox or edge");
		assertThatThrownBy(() -> BrowserOptionsFactory.cloud("ie")).hasMessageContaining("Safari");
	}
}
