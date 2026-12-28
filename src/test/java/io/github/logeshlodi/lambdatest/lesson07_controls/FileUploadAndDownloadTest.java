package io.github.logeshlodi.lambdatest.lesson07_controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chromium.HasCdp;
import org.openqa.selenium.remote.LocalFileDetector;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.FluentWait;
import org.testng.annotations.Test;

import io.github.logeshlodi.lambdatest.support.BaseTest;
import io.github.logeshlodi.lambdatest.support.ControlsSite;

/**
 * Lesson 7: files. Upload: send the file's absolute path to the {@code <input type="file">}
 * (several files: one path per line); never click the input, that opens the operating system's
 * dialog, which Selenium can't reach. Download: let the browser save into a folder of yours,
 * wait for the file, and check it.
 *
 * <p>Each test writes into a fresh temporary folder.
 * Chrome and Edge are told where to save through the DevTools protocol ({@link HasCdp}). Firefox
 * takes that folder only when it starts, so for Firefox the test fetches the link's file with Java's
 * {@link HttpClient}, which checks the same thing: the link gives the file.
 *
 * <p>Dec 2026 (coverage round): new, on www.selenium.dev/selenium/web/upload.html (the test only
 * chooses the files, it does not send them) and /downloads/download.html.
 */
public class FileUploadAndDownloadTest extends BaseTest {

	@Test(description = "choose two files to upload")
	public void upload() throws IOException {
		WebDriver driver = driver();
		Path folder = Files.createTempDirectory("controls-");
		Path first = Files.writeString(folder.resolve("first.txt"), "first file");
		Path second = Files.writeString(folder.resolve("second.txt"), "second file");
		driver.get(ControlsSite.page("https://www.selenium.dev/selenium/web/upload.html", "seleniumdev/upload.html"));

		if (driver.getClass() == RemoteWebDriver.class) {
			// On a Grid or LambdaTest the file must first be copied to the remote machine.
			((RemoteWebDriver) driver).setFileDetector(new LocalFileDetector());
		}
		WebElement input = driver.findElement(By.id("upload"));
		input.sendKeys(first.toAbsolutePath() + "\n" + second.toAbsolutePath());

		@SuppressWarnings("unchecked")
		List<String> chosen = (List<String>) ((JavascriptExecutor) driver)
				.executeScript("return Array.from(arguments[0].files).map(f => f.name);", input);
		assertThat(chosen).containsExactly("first.txt", "second.txt");
	}

	@Test(description = "download a file and check it")
	public void download() throws IOException, InterruptedException {
		WebDriver driver = driver();
		Path folder = Files.createTempDirectory("controls-");
		driver.get(ControlsSite.page("https://www.selenium.dev/selenium/web/downloads/download.html", "seleniumdev/downloads/download.html"));
		WebElement link = driver.findElement(By.linkText("File 1"));

		String content;
		if (driver instanceof HasCdp devTools) {
			devTools.executeCdpCommand("Browser.setDownloadBehavior",
					Map.of("behavior", "allow", "downloadPath", folder.toAbsolutePath().toString()));
			link.click();
			Path file = folder.resolve("file_1.txt");
			new FluentWait<>(file).withTimeout(Duration.ofSeconds(20)).pollingEvery(Duration.ofMillis(250))
					.until(path -> Files.isRegularFile(path) && path.toFile().length() > 0);
			content = Files.readString(file);
		} else {
			HttpResponse<String> response = HttpClient.newHttpClient().send(
					HttpRequest.newBuilder(URI.create(link.getDomProperty("href"))).timeout(Duration.ofSeconds(20)).build(),
					HttpResponse.BodyHandlers.ofString());
			assertThat(response.statusCode()).isEqualTo(200);
			content = response.body();
		}
		assertThat(content).isNotBlank();
	}
}
