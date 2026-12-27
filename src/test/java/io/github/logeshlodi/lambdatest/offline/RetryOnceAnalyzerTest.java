package io.github.logeshlodi.lambdatest.offline;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;

import org.testng.annotations.Test;

import io.github.logeshlodi.lambdatest.lesson05_listeners_retry.RetryOnceAnalyzer;

/**
 * Lesson 5, without a browser: a test that fails on its first attempt and passes on its second.
 * With {@link RetryOnceAnalyzer} the run passes; TestNG lists the first attempt as skipped (retried).
 */
public class RetryOnceAnalyzerTest {

	private static final AtomicInteger RUNS = new AtomicInteger();

	@Test(retryAnalyzer = RetryOnceAnalyzer.class, description = "Fails once, then passes on the retry")
	public void passesOnTheSecondAttempt() {
		assertThat(RUNS.incrementAndGet()).as("attempt number").isGreaterThan(1);
	}

	@Test
	public void theAnalyzerStopsAtTheLimit() {
		RetryOnceAnalyzer analyzer = new RetryOnceAnalyzer();
		assertThat(analyzer.retry(null)).isTrue();
		assertThat(analyzer.retry(null)).isFalse();
	}
}
