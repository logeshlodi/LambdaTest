package com.lodi.lambdatest.offline;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import com.lodi.lambdatest.config.Settings;

public class SettingsTest {

	@AfterMethod(alwaysRun = true)
	public void clear() {
		System.clearProperty("wait.seconds");
		System.clearProperty("settings.test.key");
	}

	@Test
	public void defaultsComeFromConfigProperties() {
		assertThat(Settings.get("lt.hub", null)).isEqualTo("https://hub.lambdatest.com/wd/hub");
		assertThat(Settings.optional("grid.url")).isEmpty();
	}

	@Test
	public void aSystemPropertyOverridesTheDefault() {
		System.setProperty("wait.seconds", "3");
		assertThat(Settings.waitTimeout()).isEqualTo(Duration.ofSeconds(3));
	}

	@Test
	public void blankValuesFallBack() {
		System.setProperty("settings.test.key", "   ");
		assertThat(Settings.get("settings.test.key", "fallback")).isEqualTo("fallback");
	}

	@Test
	public void noCredentialsAreStoredInTheDefaults() {
		assertThat(Settings.optional("LT_ACCESS_KEY")).isEmpty();
		assertThat(Settings.optional("accessKey")).isEmpty();
	}
}
