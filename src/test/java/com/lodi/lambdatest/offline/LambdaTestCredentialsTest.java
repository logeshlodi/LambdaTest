package com.lodi.lambdatest.offline;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;

import org.testng.annotations.Test;

import com.lodi.lambdatest.config.LambdaTestCredentials;

public class LambdaTestCredentialsTest {

	@Test
	public void bothVariablesGiveCredentials() {
		var credentials = LambdaTestCredentials.from(Map.of("LT_USERNAME", "learner", "LT_ACCESS_KEY", "fake-key"));
		assertThat(credentials).hasValueSatisfying(c -> {
			assertThat(c.username()).isEqualTo("learner");
			assertThat(c.accessKey()).isEqualTo("fake-key");
		});
	}

	@Test
	public void missingOrBlankVariablesGiveNothing() {
		assertThat(LambdaTestCredentials.from(Map.of())).isEmpty();
		assertThat(LambdaTestCredentials.from(Map.of("LT_USERNAME", "learner"))).isEmpty();
		assertThat(LambdaTestCredentials.from(Map.of("LT_USERNAME", "learner", "LT_ACCESS_KEY", "  "))).isEmpty();
	}

	@Test
	public void toStringHidesTheAccessKey() {
		var credentials = new LambdaTestCredentials("learner", "fake-key");
		assertThat(credentials.toString()).contains("learner").doesNotContain("fake-key");
	}

	@Test
	public void blankValuesAreRejected() {
		assertThatThrownBy(() -> new LambdaTestCredentials("learner", "")).isInstanceOf(IllegalArgumentException.class);
	}
}
