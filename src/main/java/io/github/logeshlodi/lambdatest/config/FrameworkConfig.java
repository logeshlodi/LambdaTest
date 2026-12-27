package io.github.logeshlodi.lambdatest.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;

/**
 * One place for every setting.
 *
 * <p>Order of precedence, highest first:
 * <ol>
 * <li>a JVM system property, for example {@code -Dlocal.browser=firefox} on the Maven command line;</li>
 * <li>{@code config.properties} on the classpath (the defaults, in {@code src/main/resources}).</li>
 * </ol>
 *
 * <p>Secrets are different: the LambdaTest user name and access key are read from the environment
 * only ({@link #lambdaTestCredentials()}), so they can never end up in a committed file. The first
 * version of this repo had them typed into the test class, which made them public.
 */
public final class FrameworkConfig {

	private static final Properties DEFAULTS = load("config.properties");

	private FrameworkConfig() {
	}

	/** The value for {@code key}, or {@code fallback} when it is missing or blank. */
	public static String get(String key, String fallback) {
		String fromSystem = System.getProperty(key);
		if (fromSystem != null && !fromSystem.isBlank()) {
			return fromSystem.trim();
		}
		String fromFile = DEFAULTS.getProperty(key);
		if (fromFile != null && !fromFile.isBlank()) {
			return fromFile.trim();
		}
		return fallback;
	}

	public static Optional<String> optional(String key) {
		return Optional.ofNullable(get(key, null));
	}

	public static boolean flag(String key) {
		return Boolean.parseBoolean(get(key, "false"));
	}

	public static Duration waitTimeout() {
		return Duration.ofSeconds(Long.parseLong(get("wait.seconds", "15")));
	}

	/** LambdaTest credentials from the real environment. */
	public static Optional<LambdaTestCredentials> lambdaTestCredentials() {
		return LambdaTestCredentials.from(System.getenv());
	}

	/** Reads credentials from any map, so tests can pass a fake environment. */
	public static Optional<LambdaTestCredentials> lambdaTestCredentials(Map<String, String> environment) {
		return LambdaTestCredentials.from(environment);
	}

	private static Properties load(String resource) {
		Properties properties = new Properties();
		try (InputStream in = FrameworkConfig.class.getClassLoader().getResourceAsStream(resource)) {
			if (in != null) {
				properties.load(in);
			}
		} catch (IOException e) {
			throw new UncheckedIOException("Cannot read " + resource, e);
		}
		return properties;
	}
}
