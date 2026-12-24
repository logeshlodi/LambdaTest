package com.lodi.lambdatest.offline;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;

import org.testng.annotations.Test;

import com.lodi.lambdatest.t05_listeners_retry.RetryOnce;

/**
 * Lesson 5, without a browser: a test that fails on its first attempt and passes on its second.
 * With {@link RetryOnce} the run passes; TestNG lists the first attempt as skipped (retried).
 */
public class RetryAnalyzerTest {

	private static final AtomicInteger RUNS = new AtomicInteger();

	@Test(retryAnalyzer = RetryOnce.class, description = "Fails once, then passes on the retry")
	public void passesOnTheSecondAttempt() {
		assertThat(RUNS.incrementAndGet()).as("attempt number").isGreaterThan(1);
	}

	@Test
	public void theAnalyzerStopsAtTheLimit() {
		RetryOnce analyzer = new RetryOnce();
		assertThat(analyzer.retry(null)).isTrue();
		assertThat(analyzer.retry(null)).isFalse();
	}
}
