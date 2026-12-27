package io.github.logeshlodi.lambdatest.config;

import java.util.Map;
import java.util.Optional;

/**
 * The LambdaTest user name and access key, read from the {@code LT_USERNAME} and
 * {@code LT_ACCESS_KEY} environment variables (the names LambdaTest's own docs use).
 *
 * <p>{@link #toString()} hides the key, so the object can be logged safely.
 */
public record LambdaTestCredentials(String username, String accessKey) {

	public static final String USERNAME_VARIABLE = "LT_USERNAME";
	public static final String ACCESS_KEY_VARIABLE = "LT_ACCESS_KEY";

	public LambdaTestCredentials {
		if (username == null || username.isBlank() || accessKey == null || accessKey.isBlank()) {
			throw new IllegalArgumentException("Both the LambdaTest user name and access key are needed");
		}
	}

	/** Both variables set and not blank: credentials; otherwise empty. */
	public static Optional<LambdaTestCredentials> from(Map<String, String> environment) {
		String username = environment.get(USERNAME_VARIABLE);
		String accessKey = environment.get(ACCESS_KEY_VARIABLE);
		if (username == null || username.isBlank() || accessKey == null || accessKey.isBlank()) {
			return Optional.empty();
		}
		return Optional.of(new LambdaTestCredentials(username.trim(), accessKey.trim()));
	}

	@Override
	public String toString() {
		return "LambdaTestCredentials[username=" + username + ", accessKey=****]";
	}
}
