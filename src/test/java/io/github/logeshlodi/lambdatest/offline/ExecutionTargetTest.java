package io.github.logeshlodi.lambdatest.offline;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Optional;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.github.logeshlodi.lambdatest.config.LambdaTestCredentials;
import io.github.logeshlodi.lambdatest.driver.ExecutionTarget;

public class ExecutionTargetTest {

	private static final Optional<LambdaTestCredentials> CREDENTIALS = Optional
			.of(new LambdaTestCredentials("learner", "fake-key"));

	@DataProvider
	public Object[][] automaticChoices() {
		return new Object[][] {
				{ Optional.empty(), null, ExecutionTarget.LOCAL },
				{ Optional.empty(), "http://localhost:4444", ExecutionTarget.GRID },
				{ CREDENTIALS, null, ExecutionTarget.LAMBDATEST },
				// Credentials win over a Grid URL: the cloud is what this repo is about.
				{ CREDENTIALS, "http://localhost:4444", ExecutionTarget.LAMBDATEST }, };
	}

	@Test(dataProvider = "automaticChoices")
	public void choosesTheTargetFromWhatIsConfigured(Optional<LambdaTestCredentials> credentials, String gridUrl,
			ExecutionTarget expected) {
		assertThat(ExecutionTarget.resolve(null, credentials, gridUrl)).isEqualTo(expected);
	}

	@Test
	public void anExplicitTargetWins() {
		assertThat(ExecutionTarget.resolve("local", CREDENTIALS, "http://localhost:4444")).isEqualTo(ExecutionTarget.LOCAL);
	}

	@Test
	public void anExplicitTargetNeedsItsSettings() {
		assertThatThrownBy(() -> ExecutionTarget.resolve("lambdatest", Optional.empty(), null))
				.hasMessageContaining("LT_USERNAME");
		assertThatThrownBy(() -> ExecutionTarget.resolve("grid", Optional.empty(), "")).hasMessageContaining("grid.url");
	}
}
