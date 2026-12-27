package io.github.logeshlodi.lambdatest.support;

import java.lang.reflect.Method;
import java.util.Optional;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Parameters;

import io.github.logeshlodi.lambdatest.config.FrameworkConfig;
import io.github.logeshlodi.lambdatest.driver.BrowserSpec;
import io.github.logeshlodi.lambdatest.driver.DriverFactory;
import io.github.logeshlodi.lambdatest.driver.ExecutionTarget;
import io.github.logeshlodi.lambdatest.pages.PlaygroundHomePage;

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
	protected PlaygroundHomePage openPlayground() {
		ExecutionTarget target = DriverFactory.currentTarget();
		boolean live = target == ExecutionTarget.LAMBDATEST && !FrameworkConfig.flag("lt.tunnel");
		String url = DriverFactory.startUrl(target, live ? Optional.empty() : Optional.of(PracticeSite.homeUrl()));
		return new PlaygroundHomePage(driver()).open(url);
	}
}
