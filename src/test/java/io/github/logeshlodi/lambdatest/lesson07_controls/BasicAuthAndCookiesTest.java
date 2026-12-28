package io.github.logeshlodi.lambdatest.lesson07_controls;

import static org.assertj.core.api.Assertions.assertThat;

import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.Test;

import io.github.logeshlodi.lambdatest.support.BaseTest;
import io.github.logeshlodi.lambdatest.support.ControlsSite;

/**
 * Lesson 7: HTTP basic authentication, cookies and the browser's storage.
 * <ul>
 *   <li>The browser's own login pop-up is not part of the page; put the login in the address
 *       ({@code https://user:password@host/...}) and the browser sends it when the site asks.</li>
 *   <li>Cookies through {@code driver.manage()}; local and session storage through JavaScript.
 *       Both belong to the open site, so open one of its pages first.</li>
 * </ul>
 *
 * <p>Dec 2026 (coverage round): new, on the-internet.herokuapp.com/basic_auth (demo login
 * admin / admin, printed by the site) and its home page.
 */
public class BasicAuthAndCookiesTest extends BaseTest {

	private static final String HOME = "https://the-internet.herokuapp.com/";

	@Test(description = "log in through the address")
	public void basicAuth() {
		WebDriver driver = driver();
		String address = ControlsSite.page("https://the-internet.herokuapp.com/basic_auth", "theinternet/basic_auth.html");
		driver.get(address.replaceFirst("://", "://admin:admin@"));
		assertThat(driver.findElement(By.cssSelector(".example p")).getText())
				.startsWith("Congratulations! You must have the proper credentials.");
	}

	@Test(description = "add, read and delete cookies")
	public void cookies() {
		WebDriver driver = driver();
		driver.get(ControlsSite.page(HOME, "theinternet/index.html"));
		driver.manage().addCookie(new Cookie("lesson", "cookies"));
		driver.navigate().refresh();
		assertThat(driver.manage().getCookieNamed("lesson").getValue()).isEqualTo("cookies");

		driver.manage().deleteCookieNamed("lesson");
		assertThat(driver.manage().getCookieNamed("lesson")).isNull();
		driver.manage().deleteAllCookies();
		assertThat(driver.manage().getCookies()).isEmpty();
	}

	@Test(description = "local and session storage survive a reload")
	public void storage() {
		WebDriver driver = driver();
		driver.get(ControlsSite.page(HOME, "theinternet/index.html"));
		JavascriptExecutor javascript = (JavascriptExecutor) driver;
		javascript.executeScript("localStorage.setItem('theme', 'dark'); sessionStorage.setItem('step', '2');");
		driver.navigate().refresh();
		assertThat(javascript.executeScript("return localStorage.getItem('theme');")).isEqualTo("dark");
		assertThat(javascript.executeScript("return sessionStorage.getItem('step');")).isEqualTo("2");
		javascript.executeScript("localStorage.clear(); sessionStorage.clear();");
		assertThat(javascript.executeScript("return localStorage.getItem('theme');")).isNull();
	}
}
