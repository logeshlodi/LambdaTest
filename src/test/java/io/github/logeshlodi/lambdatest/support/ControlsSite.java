package io.github.logeshlodi.lambdatest.support;

import io.github.logeshlodi.lambdatest.config.FrameworkConfig;
import io.github.logeshlodi.lambdatest.driver.DriverFactory;
import io.github.logeshlodi.lambdatest.driver.ExecutionTarget;

/**
 * Where lesson 7 (every common control) opens its pages: the live practice sites (the default,
 * {@code controls.site=live}) or their local copies in {@code src/test/resources/practice-site}
 * ({@code -Dcontrols.site=local}), the same kind of switch as lesson 1's {@code -Dscript.site}.
 *
 * <p>The live pages are the-internet.herokuapp.com, Selenium's own test pages on selenium.dev,
 * jQuery UI's demos and LetCode, which serve browsers on CI machines (the LambdaTest playground
 * shows them a bot check, see {@code LiveSiteCheck}). On the LambdaTest grid without a tunnel the
 * cloud browser can't open pages on your machine, so it always gets the live pages there.
 *
 * <p>Dec 2026 (coverage round): new.
 */
public final class ControlsSite {

	private ControlsSite() {
	}

	/** True unless {@code controls.site=local} (and always on LambdaTest without a tunnel). */
	public static boolean live() {
		if (DriverFactory.currentTarget() == ExecutionTarget.LAMBDATEST && !FrameworkConfig.flag("lt.tunnel")) {
			return true;
		}
		return !"local".equalsIgnoreCase(FrameworkConfig.get("controls.site", "live"));
	}

	/** {@code liveUrl}, or the local copy {@code localCopy} (a path under practice-site/). */
	public static String page(String liveUrl, String localCopy) {
		return live() ? liveUrl : PracticeSite.url(localCopy);
	}
}
