package io.github.logeshlodi.lambdatest.lesson05_listeners_retry;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestResult;

import io.github.logeshlodi.lambdatest.driver.DriverFactory;
import io.github.logeshlodi.lambdatest.driver.ExecutionTarget;
import io.github.logeshlodi.lambdatest.support.DriverContext;
import io.github.logeshlodi.lambdatest.support.FailureDetails;

/**
 * Lesson 5: a TestNG listener, code that runs around every test without the tests knowing.
 *
 * <p>Right after each test method, while its browser is still open:
 * <ul>
 * <li>on LambdaTest, it marks the session passed or failed on the dashboard
 * ({@code lambda-status}), which lesson 1 does by hand in an {@code @AfterMethod};</li>
 * <li>on a failure, it saves a screenshot to {@code target/screenshots}.</li>
 * </ul>
 *
 * <p>It is an {@link IInvokedMethodListener} because {@code afterInvocation} runs before
 * {@code @AfterMethod} quits the browser. Register it in a suite file ({@code <listeners>}), with
 * {@code @Listeners} on a class, or through {@code META-INF/services}.
 */
public class CloudStatusListener implements IInvokedMethodListener {

	private static final Logger LOG = LoggerFactory.getLogger(CloudStatusListener.class);
	private static final Path SCREENSHOTS = Path.of("target", "screenshots");

	@Override
	public void afterInvocation(IInvokedMethod method, ITestResult result) {
		if (!method.isTestMethod()) {
			return;
		}
		WebDriver driver = DriverContext.current();
		if (driver == null) {
			return;
		}
		boolean passed = result.getStatus() == ITestResult.SUCCESS;
		if (DriverFactory.currentTarget() == ExecutionTarget.LAMBDATEST) {
			((JavascriptExecutor) driver).executeScript("lambda-status=" + (passed ? "passed" : "failed"));
		}
		if (!passed) {
			FailureDetails.log(driver, result.getMethod().getQualifiedName());
			if (driver instanceof TakesScreenshot camera) {
				saveScreenshot(camera, result);
			}
		}
	}

	private static void saveScreenshot(TakesScreenshot camera, ITestResult result) {
		try {
			Files.createDirectories(SCREENSHOTS);
			String name = result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName()
					+ "-" + System.currentTimeMillis() + ".png";
			Path file = SCREENSHOTS.resolve(name);
			Files.write(file, camera.getScreenshotAs(OutputType.BYTES));
			LOG.info("Screenshot of the failure: {}", file.toAbsolutePath());
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		} catch (RuntimeException e) {
			// A screenshot must never hide the real failure.
			LOG.warn("Could not take a screenshot: {}", e.getMessage());
		}
	}
}
