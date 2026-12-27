package io.github.logeshlodi.lambdatest.offline;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import io.github.logeshlodi.lambdatest.config.FrameworkConfig;

public class FrameworkConfigTest {

	@AfterMethod(alwaysRun = true)
	public void clear() {
		System.clearProperty("wait.seconds");
		System.clearProperty("settings.test.key");
	}

	@Test
	public void defaultsComeFromConfigProperties() {
		assertThat(FrameworkConfig.get("lt.hub", null)).isEqualTo("https://hub.lambdatest.com/wd/hub");
		assertThat(FrameworkConfig.optional("grid.url")).isEmpty();
	}

	@Test
	public void aSystemPropertyOverridesTheDefault() {
		System.setProperty("wait.seconds", "3");
		assertThat(FrameworkConfig.waitTimeout()).isEqualTo(Duration.ofSeconds(3));
	}

	@Test
	public void blankValuesFallBack() {
		System.setProperty("settings.test.key", "   ");
		assertThat(FrameworkConfig.get("settings.test.key", "fallback")).isEqualTo("fallback");
	}

	@Test
	public void noCredentialsAreStoredInTheDefaults() {
		assertThat(FrameworkConfig.optional("LT_ACCESS_KEY")).isEmpty();
		assertThat(FrameworkConfig.optional("accessKey")).isEmpty();
	}
}
