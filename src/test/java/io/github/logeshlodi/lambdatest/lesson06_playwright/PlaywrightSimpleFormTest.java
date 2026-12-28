package io.github.logeshlodi.lambdatest.lesson06_playwright;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.util.Map;
import java.util.Optional;

import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

import io.github.logeshlodi.lambdatest.config.LambdaTestCredentials;
import io.github.logeshlodi.lambdatest.driver.PlaywrightCloudEndpoint;
import io.github.logeshlodi.lambdatest.support.PracticeSite;

/**
 * Lesson 6: the assignment's Simple Form check again, written with Playwright for Java instead of Selenium.
 *
 * <p>With {@code LT_USERNAME} and {@code LT_ACCESS_KEY} set, it connects to a browser on LambdaTest and
 * opens the live Selenium Playground. Without them, it starts Playwright's own headless Chromium and opens
 * the local copy of the page, so it runs anywhere. Compare it with lesson 1: no driver, no explicit waits
 * (Playwright's locators and {@code assertThat} wait by themselves), and the cloud is one {@code connect} call.
 *
 * <p>Run: {@code ./mvnw test -Dsuite=suites/playwright.xml}. The first local run downloads Chromium.
 * Idea from the bookmarked ortoniKC/LambdaTest-Playwright-Java (MIT); the code here is new.
 */
public class PlaywrightSimpleFormTest {

	private static final String LIVE_URL = "https://www.lambdatest.com/selenium-playground/simple-form-demo";

	private Playwright playwright;
	private Browser browser;
	private Page page;
	private boolean onCloud;

	@BeforeMethod
	public void openBrowser(java.lang.reflect.Method method) {
		Optional<LambdaTestCredentials> credentials = LambdaTestCredentials.from(System.getenv());
		onCloud = credentials.isPresent();
		if (onCloud) {
			// A remote browser needs no local browser binaries, so skip the download.
			playwright = Playwright.create(new Playwright.CreateOptions()
					.setEnv(Map.of("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1")));
			PlaywrightCloudEndpoint endpoint = PlaywrightCloudEndpoint.of("pw-chromium", "Windows 11",
					"learn-selenium-lambdatest-cloud lesson 6", method.getName(), credentials.get());
			System.out.println("Connecting with " + endpoint); // toString() hides the access key
			browser = playwright.chromium().connect(endpoint.url());
		} else {
			playwright = Playwright.create();
			browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
		}
		page = browser.newPage();
	}

	@Test
	public void showsTheMessageTyped() {
		page.navigate(onCloud ? LIVE_URL : PracticeSite.homeUrl().replace("index.html", "simple-form-demo.html"));

		page.locator("#user-message").fill("Welcome to LambdaTest");
		page.locator("#showInput").click();

		assertThat(page.locator("#message")).hasText("Welcome to LambdaTest");
	}

	@Test
	public void findsTheFormByItsPlaceholderAndRole() {
		page.navigate(onCloud ? LIVE_URL : PracticeSite.homeUrl().replace("index.html", "simple-form-demo.html"));

		// User-facing locators: what a person sees, not ids. They survive a redesign better.
		page.getByPlaceholder("Please enter your Message").fill("Playwright locators");
		page.getByRole(com.microsoft.playwright.options.AriaRole.BUTTON,
				new Page.GetByRoleOptions().setName("Get Checked Value")).click();

		assertThat(page.locator("#message")).hasText("Playwright locators");
	}

	@AfterMethod(alwaysRun = true)
	public void closeBrowser(ITestResult result) {
		try {
			if (onCloud && page != null) {
				// LambdaTest reads the result from this special evaluate call, like lambda-status in Selenium.
				String status = result.isSuccess() ? "passed" : "failed";
				page.evaluate("_ => {}", "lambdatest_action: {\"action\": \"setTestStatus\", \"arguments\": {\"status\":\""
						+ status + "\", \"remark\": \"" + result.getMethod().getMethodName() + "\"}}");
			}
		} finally {
			if (browser != null) {
				browser.close();
			}
			if (playwright != null) {
				playwright.close();
			}
		}
	}
}
