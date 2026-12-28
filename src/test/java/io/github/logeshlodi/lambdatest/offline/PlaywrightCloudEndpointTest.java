package io.github.logeshlodi.lambdatest.offline;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.openqa.selenium.json.Json;
import org.testng.annotations.Test;

import io.github.logeshlodi.lambdatest.config.LambdaTestCredentials;
import io.github.logeshlodi.lambdatest.driver.PlaywrightCloudEndpoint;

public class PlaywrightCloudEndpointTest {

	private final LambdaTestCredentials credentials = new LambdaTestCredentials("learner", "fake-key");

	@Test
	public void theCapabilitiesTravelInTheAddressAsUrlEncodedJson() {
		var endpoint = PlaywrightCloudEndpoint.of("pw-chromium", "Windows 11", "Lesson 6", "Simple form", credentials);

		assertThat(endpoint.url()).startsWith(PlaywrightCloudEndpoint.BASE).doesNotContain("{", " ");
		String json = URLDecoder.decode(endpoint.url().substring(PlaywrightCloudEndpoint.BASE.length()),
				StandardCharsets.UTF_8);
		Map<String, Object> capabilities = new Json().toType(json, Json.MAP_TYPE);
		assertThat(capabilities).containsEntry("browserName", "pw-chromium").containsEntry("browserVersion", "latest");
		assertThat(capabilities.get("LT:Options")).asInstanceOf(org.assertj.core.api.InstanceOfAssertFactories.MAP)
				.containsEntry("platform", "Windows 11").containsEntry("build", "Lesson 6")
				.containsEntry("user", "learner").containsEntry("accessKey", "fake-key");
	}

	@Test
	public void toStringHidesTheAccessKey() {
		var endpoint = PlaywrightCloudEndpoint.of("Chrome", "Windows 11", "Lesson 6", "Simple form", credentials);

		assertThat(endpoint.toString()).contains("learner", "****").doesNotContain("fake-key");
	}

	@Test
	public void anUnknownBrowserIsRefusedBeforeAnyConnection() {
		assertThatThrownBy(() -> PlaywrightCloudEndpoint.of("Safari", "macOS Sonoma", "b", "n", credentials))
				.isInstanceOf(IllegalArgumentException.class).hasMessageContaining("pw-webkit");
	}
}
