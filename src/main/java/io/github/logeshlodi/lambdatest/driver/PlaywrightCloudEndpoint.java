package io.github.logeshlodi.lambdatest.driver;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import org.openqa.selenium.json.Json;

import io.github.logeshlodi.lambdatest.config.LambdaTestCredentials;

/**
 * The address a Playwright client connects to for a browser on LambdaTest (TestMu AI).
 *
 * <p>Selenium sends capabilities in the body of a "new session" request. Playwright instead opens a
 * WebSocket, so the capabilities travel as JSON in the address itself:
 * {@code wss://cdp.lambdatest.com/playwright?capabilities=<URL-encoded JSON>}. The vendor settings
 * still go under {@code LT:Options}, as with Selenium, and the credentials come from the environment,
 * never from the code.
 */
public final class PlaywrightCloudEndpoint {

	public static final String BASE = "wss://cdp.lambdatest.com/playwright?capabilities=";

	/** The browser names LambdaTest accepts for Playwright sessions. */
	public static final Set<String> BROWSERS = Set.of("Chrome", "MicrosoftEdge", "pw-chromium", "pw-firefox",
			"pw-webkit");

	private final Map<String, Object> capabilities;

	private PlaywrightCloudEndpoint(Map<String, Object> capabilities) {
		this.capabilities = capabilities;
	}

	public static PlaywrightCloudEndpoint of(String browserName, String platform, String build, String testName,
			LambdaTestCredentials credentials) {
		if (!BROWSERS.contains(browserName)) {
			throw new IllegalArgumentException(
					"LambdaTest runs Playwright on " + BROWSERS + ", not '" + browserName + "'");
		}
		Map<String, Object> lambdaTestOptions = new LinkedHashMap<>();
		lambdaTestOptions.put("platform", platform);
		lambdaTestOptions.put("build", build);
		lambdaTestOptions.put("name", testName);
		lambdaTestOptions.put("user", credentials.username());
		lambdaTestOptions.put("accessKey", credentials.accessKey());
		lambdaTestOptions.put("video", true);
		lambdaTestOptions.put("console", true);

		Map<String, Object> capabilities = new LinkedHashMap<>();
		capabilities.put("browserName", browserName);
		capabilities.put("browserVersion", "latest");
		capabilities.put(LambdaTestOptionsFactory.OPTIONS_KEY, lambdaTestOptions);
		return new PlaywrightCloudEndpoint(capabilities);
	}

	/** The capabilities as JSON, exactly as they are sent. Holds the access key: never log it. */
	public String capabilitiesJson() {
		return new Json().toJson(capabilities);
	}

	/** The WebSocket address for {@code BrowserType.connect(..)}. Holds the access key: never log it. */
	public String url() {
		return BASE + URLEncoder.encode(capabilitiesJson(), StandardCharsets.UTF_8);
	}

	/** Safe to print: the same JSON with the access key replaced. */
	@Override
	public String toString() {
		@SuppressWarnings("unchecked")
		Map<String, Object> options = new LinkedHashMap<>(
				(Map<String, Object>) capabilities.get(LambdaTestOptionsFactory.OPTIONS_KEY));
		options.put("accessKey", "****");
		Map<String, Object> safe = new LinkedHashMap<>(capabilities);
		safe.put(LambdaTestOptionsFactory.OPTIONS_KEY, options);
		return "PlaywrightCloudEndpoint" + new Json().toJson(safe);
	}
}
