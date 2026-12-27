package io.github.logeshlodi.lambdatest.driver;

import java.util.Locale;

import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.safari.SafariOptions;

/**
 * Builds the W3C options object for a browser name.
 *
 * <p>Selenium 4 replaced {@code DesiredCapabilities} with one options class per browser
 * ({@code ChromeOptions}, {@code FirefoxOptions}, ...). They set {@code browserName} for you and
 * know the browser's own arguments, such as headless mode.
 */
public final class BrowserOptionsFactory {

	private BrowserOptionsFactory() {
	}

	/** Options for a local or Grid browser: chrome, firefox or edge. */
	public static MutableCapabilities local(String browser, boolean headless) {
		return switch (normalise(browser)) {
		case "chrome" -> {
			ChromeOptions options = new ChromeOptions();
			if (headless) {
				options.addArguments("--headless=new", "--window-size=1920,1080");
			}
			yield options;
		}
		case "firefox" -> {
			FirefoxOptions options = new FirefoxOptions();
			if (headless) {
				options.addArguments("-headless", "-width=1920", "-height=1080");
			}
			yield options;
		}
		case "edge" -> {
			EdgeOptions options = new EdgeOptions();
			// A fresh Edge profile shows first-run pages and can stall its first page load on a
			// new CI runner; these switches skip that.
			options.addArguments("--no-first-run", "--no-default-browser-check", "--disable-dev-shm-usage");
			if (headless) {
				options.addArguments("--headless=new", "--window-size=1920,1080");
			}
			yield options;
		}
		default -> throw new IllegalArgumentException(
				"Unknown local browser '" + browser + "': use chrome, firefox or edge");
		};
	}

	/** Options for a cloud browser: the cloud also offers Safari. Headless does not apply there. */
	public static MutableCapabilities cloud(String browser) {
		return switch (normalise(browser)) {
		case "chrome" -> new ChromeOptions();
		case "firefox" -> new FirefoxOptions();
		case "edge" -> new EdgeOptions();
		case "safari" -> new SafariOptions();
		default -> throw new IllegalArgumentException(
				"Unknown cloud browser '" + browser + "': use Chrome, Firefox, Edge or Safari");
		};
	}

	static String normalise(String browser) {
		String name = browser == null ? "" : browser.trim().toLowerCase(Locale.ROOT);
		return switch (name) {
		case "microsoftedge", "msedge" -> "edge";
		case "googlechrome" -> "chrome";
		default -> name;
		};
	}
}
