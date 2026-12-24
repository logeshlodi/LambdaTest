package com.lodi.lambdatest.support;

import java.lang.reflect.Method;
import java.util.Optional;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Parameters;

import com.lodi.lambdatest.config.Settings;
import com.lodi.lambdatest.driver.BrowserSpec;
import com.lodi.lambdatest.driver.DriverFactory;
import com.lodi.lambdatest.driver.ExecutionTarget;
import com.lodi.lambdatest.pages.PlaygroundHome;

/**
 * Starts a fresh browser for every test method and quits it afterwards (test isolation: no test
 * depends on what an earlier one left behind). Lessons 2 to 5 extend this class.
 */
public abstract class BaseTest {

	@Parameters({ "browser", "version", "platform" })
	@BeforeMethod(alwaysRun = true)
	public void startBrowser(Method method, @org.testng.annotations.Optional("Chrome") String browser,
			@org.testng.annotations.Optional("latest") String version,
			@org.testng.annotations.Optional("Windows 11") String platform) {
		DriverContext.start(new BrowserSpec(browser, version, platform),
				method.getDeclaringClass().getSimpleName() + "." + method.getName());
	}

	@AfterMethod(alwaysRun = true)
	public void quitBrowser() {
		DriverContext.quit();
	}

	protected WebDriver driver() {
		return DriverContext.current();
	}

	/** Opens the playground: the local practice pages, or the live site on LambdaTest. */
	protected PlaygroundHome openPlayground() {
		ExecutionTarget target = DriverFactory.currentTarget();
		boolean live = target == ExecutionTarget.LAMBDATEST && !Settings.flag("lt.tunnel");
		String url = DriverFactory.startUrl(target, live ? Optional.empty() : Optional.of(PracticeSite.homeUrl()));
		return new PlaygroundHome(driver()).open(url);
	}
}
