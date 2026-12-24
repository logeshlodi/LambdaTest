package com.lodi.lambdatest.driver;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.Optional;

import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.lodi.lambdatest.config.LambdaTestCredentials;
import com.lodi.lambdatest.config.Settings;

/**
 * Starts a browser on the {@link ExecutionTarget} chosen by the settings (Factory pattern): the
 * tests ask for a driver and never decide themselves where it runs.
 *
 * <p>Replaces the old static {@code DriverManager}, whose single static driver was shared by the
 * four tests that testng.xml runs in parallel.
 */
public final class DriverFactory {

	private static final Logger LOG = LoggerFactory.getLogger(DriverFactory.class);

	private DriverFactory() {
	}

	/** The target for this run, from {@code target}, the LT_* variables and {@code grid.url}. */
	public static ExecutionTarget currentTarget() {
		return ExecutionTarget.resolve(Settings.get("target", null), Settings.lambdaTestCredentials(),
				Settings.get("grid.url", null));
	}

	/** Starts a browser for {@code spec}; {@code testName} is shown on the LambdaTest dashboard. */
	public static WebDriver start(BrowserSpec spec, String testName) {
		ExecutionTarget target = currentTarget();
		String localBrowser = Settings.get("local.browser", "chrome");
		boolean headless = Settings.flag("headless");
		return switch (target) {
		case LOCAL -> {
			LOG.info("Local {} (headless={}) for {}; testng.xml asked for {}", localBrowser, headless, testName, spec);
			yield local(localBrowser, headless);
		}
		case GRID -> {
			String gridUrl = Settings.get("grid.url", null);
			LOG.info("Selenium Grid {} with {} for {}", gridUrl, localBrowser, testName);
			yield new RemoteWebDriver(toUrl(gridUrl), BrowserOptions.local(localBrowser, headless));
		}
		case LAMBDATEST -> {
			LambdaTestCredentials credentials = Settings.lambdaTestCredentials().orElseThrow();
			MutableCapabilities options = LambdaTestOptions.build(spec, credentials,
					Settings.get("lt.build", "Selenium 101 certification"), testName, Settings.flag("lt.tunnel"),
					Settings.get("lt.tunnel.name", null));
			LOG.info("LambdaTest {} for {}", spec, testName);
			yield new RemoteWebDriver(toUrl(Settings.get("lt.hub", "https://hub.lambdatest.com/wd/hub")), options);
		}
		};
	}

	static WebDriver local(String browser, boolean headless) {
		MutableCapabilities options = BrowserOptions.local(browser, headless);
		if (options instanceof ChromeOptions chrome) {
			return new ChromeDriver(chrome);
		}
		if (options instanceof FirefoxOptions firefox) {
			return new FirefoxDriver(firefox);
		}
		if (options instanceof EdgeOptions edge) {
			return new EdgeDriver(edge);
		}
		throw new IllegalArgumentException("No local driver for " + browser);
	}

	/** The start page: -Dapp.url, else the live playground on LambdaTest, else {@code localPages}. */
	public static String startUrl(ExecutionTarget target, Optional<String> localPages) {
		Optional<String> configured = Settings.optional("app.url");
		if (configured.isPresent()) {
			return configured.get();
		}
		if (target == ExecutionTarget.LAMBDATEST && !Settings.flag("lt.tunnel")) {
			return Settings.get("live.url", "https://www.lambdatest.com/selenium-playground/");
		}
		return localPages.orElseGet(() -> Settings.get("live.url", "https://www.lambdatest.com/selenium-playground/"));
	}

	private static URL toUrl(String url) {
		try {
			return URI.create(url).toURL();
		} catch (MalformedURLException | IllegalArgumentException e) {
			throw new IllegalArgumentException("Not a valid URL: " + url, e);
		}
	}
}
