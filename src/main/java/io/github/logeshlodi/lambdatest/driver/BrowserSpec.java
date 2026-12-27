package io.github.logeshlodi.lambdatest.driver;

/**
 * The browser a test asks for, as written in a {@code <test>} block of suites/certification.xml:
 * {@code browser}, {@code version} and {@code platform}.
 *
 * <p>The LambdaTest cloud uses all three. A local browser or a Selenium Grid uses
 * {@code -Dlocal.browser} instead, because your machine has one version of each browser and no
 * choice of operating system.
 */
public record BrowserSpec(String browser, String version, String platform) {

	public BrowserSpec {
		browser = blankToDefault(browser, "Chrome");
		version = blankToDefault(version, "latest");
		platform = blankToDefault(platform, "Windows 11");
	}

	public static BrowserSpec of(String browser) {
		return new BrowserSpec(browser, null, null);
	}

	private static String blankToDefault(String value, String fallback) {
		return value == null || value.isBlank() ? fallback : value.trim();
	}

	@Override
	public String toString() {
		return browser + " " + version + " on " + platform;
	}
}
