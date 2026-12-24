package com.lodi.lambdatest.driver;

import java.util.LinkedHashMap;
import java.util.Map;

import org.openqa.selenium.MutableCapabilities;

import com.lodi.lambdatest.config.LambdaTestCredentials;

/**
 * Capabilities for the LambdaTest (TestMu AI) cloud grid.
 *
 * <p>With Selenium 4 every vendor-specific setting goes in one map under a prefixed key, here
 * {@code LT:Options}. The browser name and version stay at the top level, as the W3C standard says.
 * The first version of this repo put everything at the top level of {@code DesiredCapabilities},
 * which only worked through Selenium 3's legacy protocol.
 */
public final class LambdaTestOptions {

	public static final String OPTIONS_KEY = "LT:Options";

	private LambdaTestOptions() {
	}

	public static MutableCapabilities build(BrowserSpec spec, LambdaTestCredentials credentials, String build,
			String testName, boolean tunnel, String tunnelName) {
		MutableCapabilities options = BrowserOptions.cloud(spec.browser());
		options.setCapability("browserVersion", spec.version());

		Map<String, Object> lt = new LinkedHashMap<>();
		lt.put("username", credentials.username());
		lt.put("accessKey", credentials.accessKey());
		lt.put("platformName", spec.platform());
		lt.put("build", build);
		lt.put("name", testName);
		lt.put("plugin", "java-testNG");
		lt.put("w3c", true);
		// Recordings that make a cloud failure easy to understand. "visual" (a screenshot per step)
		// and "network" add run time, so they are on here only because this suite is small.
		lt.put("video", true);
		lt.put("visual", true);
		lt.put("network", true);
		lt.put("console", true);
		lt.put("terminal", true);
		lt.put("idleTimeout", 270);
		if (tunnel) {
			lt.put("tunnel", true);
			if (tunnelName != null && !tunnelName.isBlank()) {
				lt.put("tunnelName", tunnelName);
			}
		}
		options.setCapability(OPTIONS_KEY, lt);
		return options;
	}
}
