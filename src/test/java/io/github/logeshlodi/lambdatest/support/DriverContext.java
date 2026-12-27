package io.github.logeshlodi.lambdatest.support;

import org.openqa.selenium.WebDriver;

import io.github.logeshlodi.lambdatest.driver.BrowserSpec;
import io.github.logeshlodi.lambdatest.driver.DriverFactory;

/**
 * One browser per thread ({@link ThreadLocal}).
 *
 * <p>With {@code parallel="methods"} TestNG runs the test methods of one class on several threads
 * at once, so a driver kept in a normal field would be shared and overwritten. Each thread here
 * gets, uses and quits its own browser.
 */
public final class DriverContext {

	private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

	private DriverContext() {
	}

	public static WebDriver start(BrowserSpec spec, String testName) {
		quit();
		WebDriver driver = DriverFactory.start(spec, testName);
		DRIVER.set(driver);
		return driver;
	}

	/** This thread's browser, or {@code null} when none is running. */
	public static WebDriver current() {
		return DRIVER.get();
	}

	public static void quit() {
		WebDriver driver = DRIVER.get();
		if (driver != null) {
			try {
				driver.quit();
			} finally {
				DRIVER.remove();
			}
		}
	}
}
