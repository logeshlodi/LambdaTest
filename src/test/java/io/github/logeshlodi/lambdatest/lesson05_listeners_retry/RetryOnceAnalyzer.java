package io.github.logeshlodi.lambdatest.lesson05_listeners_retry;

import java.util.concurrent.atomic.AtomicInteger;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

import io.github.logeshlodi.lambdatest.config.FrameworkConfig;

/**
 * Lesson 5: retrying a failed test.
 *
 * <p>Cloud grids and live sites sometimes fail for reasons outside the test (a slow VM, a network
 * blip). A retry analyzer runs a failed test again, up to {@code -Dretry.count} times (default 1).
 * TestNG reports the failed attempts as skipped and the last attempt as the result.
 *
 * <p>Use it sparingly: a retry hides real flakiness. Look at every test that needed one.
 */
public class RetryOnceAnalyzer implements IRetryAnalyzer {

	private final AtomicInteger attempts = new AtomicInteger();

	@Override
	public boolean retry(ITestResult result) {
		int limit = Integer.parseInt(FrameworkConfig.get("retry.count", "1"));
		return attempts.incrementAndGet() <= limit;
	}
}
