package io.github.logeshlodi.lambdatest.support;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Logs where the browser was when a test failed: the address, the title and the start of the
 * visible text. In CI this is often enough to see why (a changed page, a cookie banner, a
 * "checking your browser" page) without downloading anything.
 */
public final class FailureDetails {

	private static final Logger LOG = LoggerFactory.getLogger(FailureDetails.class);

	private FailureDetails() {
	}

	public static void log(WebDriver driver, String testName) {
		if (driver == null) {
			return;
		}
		try {
			String text = driver.findElement(By.tagName("body")).getText().replaceAll("\\s+", " ");
			LOG.warn("{} failed on {} (title \"{}\"). Page text starts: {}", testName, driver.getCurrentUrl(),
					driver.getTitle(), text.length() > 400 ? text.substring(0, 400) + "..." : text);
		} catch (RuntimeException e) {
			LOG.warn("{} failed; the page could not be read: {}", testName, e.getMessage());
		}
	}
}
