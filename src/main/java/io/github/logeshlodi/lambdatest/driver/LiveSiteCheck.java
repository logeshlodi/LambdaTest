package io.github.logeshlodi.lambdatest.driver;

import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.SkipException;

/**
 * Recognises a "verify you are human" page and skips the test instead of failing it.
 *
 * <p>The live playground is behind Cloudflare. From CI machines it sometimes answers with
 * "Just a moment... Performing security verification" instead of the page. That is the site
 * deciding not to serve an automated browser, not a bug in the test, and a test must not try to
 * get past it. So the test is skipped with a clear reason, and the local practice pages remain the
 * every-push check.
 */
public final class LiveSiteCheck {

	private LiveSiteCheck() {
	}

	/** True when the current page is a bot or human check rather than the site. */
	public static boolean isBotCheck(WebDriver driver) {
		try {
			String title = driver.getTitle().toLowerCase(Locale.ROOT);
			String text = driver.findElement(By.tagName("body")).getText().toLowerCase(Locale.ROOT);
			return title.contains("just a moment") || text.contains("performing security verification")
					|| text.contains("verify you are human") || text.contains("checking your browser");
		} catch (RuntimeException e) {
			return false;
		}
	}

	/** Throws a {@link SkipException} when the page is a bot check; otherwise does nothing. */
	public static void skipIfBotCheck(WebDriver driver) {
		if (driver != null && isBotCheck(driver)) {
			throw new SkipException("Skipped: " + driver.getCurrentUrl()
					+ " showed a bot check (\"" + driver.getTitle() + "\") instead of the page. Not worked around.");
		}
	}
}
