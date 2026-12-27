package io.github.logeshlodi.lambdatest.driver;

import java.util.LinkedHashMap;
import java.util.Map;

import org.openqa.selenium.MutableCapabilities;

import io.github.logeshlodi.lambdatest.config.LambdaTestCredentials;

/**
 * Capabilities for the LambdaTest (TestMu AI) cloud grid.
 *
 * <p>With Selenium 4 every vendor-specific setting goes in one map under a prefixed key, here
 * {@code LT:Options}. The browser name and version stay at the top level, as the W3C standard says.
 * The first version of this repo put everything at the top level of {@code DesiredCapabilities},
 * which only worked through Selenium 3's legacy protocol.
 */
public final class LambdaTestOptionsFactory {

	public static final String OPTIONS_KEY = "LT:Options";

	private LambdaTestOptionsFactory() {
	}

	public static MutableCapabilities build(BrowserSpec spec, LambdaTestCredentials credentials, String build,
			String testName, boolean tunnel, String tunnelName) {
		MutableCapabilities options = BrowserOptionsFactory.cloud(spec.browser());
		options.setCapability("browserVersion", spec.version());

		Map<String, Object> lambdaTestOptions = new LinkedHashMap<>();
		lambdaTestOptions.put("username", credentials.username());
		lambdaTestOptions.put("accessKey", credentials.accessKey());
		lambdaTestOptions.put("platformName", spec.platform());
		lambdaTestOptions.put("build", build);
		lambdaTestOptions.put("name", testName);
		lambdaTestOptions.put("plugin", "java-testNG");
		lambdaTestOptions.put("w3c", true);
		// Recordings that make a cloud failure easy to understand. "visual" (a screenshot per step)
		// and "network" add run time, so they are on here only because this suite is small.
		lambdaTestOptions.put("video", true);
		lambdaTestOptions.put("visual", true);
		lambdaTestOptions.put("network", true);
		lambdaTestOptions.put("console", true);
		lambdaTestOptions.put("terminal", true);
		lambdaTestOptions.put("idleTimeout", 270);
		if (tunnel) {
			lambdaTestOptions.put("tunnel", true);
			if (tunnelName != null && !tunnelName.isBlank()) {
				lambdaTestOptions.put("tunnelName", tunnelName);
			}
		}
		options.setCapability(OPTIONS_KEY, lambdaTestOptions);
		return options;
	}
}
