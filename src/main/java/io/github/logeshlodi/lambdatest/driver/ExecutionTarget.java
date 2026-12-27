package io.github.logeshlodi.lambdatest.driver;

import java.util.Locale;
import java.util.Optional;

import io.github.logeshlodi.lambdatest.config.LambdaTestCredentials;

/**
 * Where the browser runs. The same test code runs on all three; only the driver changes.
 *
 * <ul>
 * <li>{@link #LOCAL}: a browser on this machine (Selenium Manager finds the driver).</li>
 * <li>{@link #GRID}: a Selenium Grid you run yourself, for example with docker-compose.yml.</li>
 * <li>{@link #LAMBDATEST}: the LambdaTest (TestMu AI) cloud grid, with the browser, version and
 * platform from suites/certification.xml.</li>
 * </ul>
 */
public enum ExecutionTarget {
	LOCAL, GRID, LAMBDATEST;

	/**
	 * {@code target} set: that one. Otherwise LambdaTest when credentials are present, a Grid when
	 * {@code grid.url} is set, and a local browser when neither is.
	 */
	public static ExecutionTarget resolve(String target, Optional<LambdaTestCredentials> credentials, String gridUrl) {
		if (target != null && !target.isBlank()) {
			ExecutionTarget chosen = valueOf(target.trim().toUpperCase(Locale.ROOT));
			if (chosen == LAMBDATEST && credentials.isEmpty()) {
				throw new IllegalStateException("target=lambdatest needs the LT_USERNAME and LT_ACCESS_KEY environment variables");
			}
			if (chosen == GRID && (gridUrl == null || gridUrl.isBlank())) {
				throw new IllegalStateException("target=grid needs -Dgrid.url, for example http://localhost:4444");
			}
			return chosen;
		}
		if (credentials.isPresent()) {
			return LAMBDATEST;
		}
		if (gridUrl != null && !gridUrl.isBlank()) {
			return GRID;
		}
		return LOCAL;
	}
}
