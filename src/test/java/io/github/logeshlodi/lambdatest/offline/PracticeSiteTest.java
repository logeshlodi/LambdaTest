package io.github.logeshlodi.lambdatest.offline;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.github.logeshlodi.lambdatest.support.PracticeSite;

/** The local pages are served and keep the locators the tests use on the live playground. */
public class PracticeSiteTest {

	private final HttpClient client = HttpClient.newBuilder().proxy(HttpClient.Builder.NO_PROXY).build();

	private HttpResponse<String> get(String page) throws Exception {
		String base = PracticeSite.homeUrl().replace("index.html", "");
		return client.send(HttpRequest.newBuilder(URI.create(base + page)).build(), HttpResponse.BodyHandlers.ofString());
	}

	@DataProvider
	public Object[][] pages() {
		return new Object[][] {
				{ "index.html", new String[] { ">Simple Form Demo<", ">Drag &amp; Drop Sliders<", ">Input Form Submit<" } },
				{ "simple-form-demo.html", new String[] { "id=\"user-message\"", "id=\"showInput\"", "Get Checked Value", "id=\"message\"" } },
				{ "drag-drop-range-sliders-demo.html", new String[] { "value=\"15\"", "id=\"rangeSuccess\"", "min=\"1\"", "max=\"100\"" } },
				{ "input-form-demo.html", new String[] { "name=\"name\"", "id=\"inputEmail4\"", "id=\"inputPassword4\"", "id=\"company\"",
						"id=\"websitename\"", "name=\"country\"", ">United States<", "id=\"inputCity\"", "id=\"inputAddress1\"",
						"id=\"inputAddress2\"", "id=\"inputState\"", "id=\"inputZip\"", ">Submit<", "success-msg",
						"Thanks for contacting us, we will get back to you shortly." } }, };
	}

	@Test(dataProvider = "pages")
	public void pageIsServedWithTheLiveLocators(String page, String[] expected) throws Exception {
		HttpResponse<String> response = get(page);
		assertThat(response.statusCode()).isEqualTo(200);
		assertThat(response.headers().firstValue("Content-Type")).hasValueSatisfying(contentType -> assertThat(contentType).startsWith("text/html"));
		assertThat(response.body()).contains(expected);
	}

	@Test
	public void unknownPagesAndPathTricksAreNotFound() throws Exception {
		assertThat(get("missing.html").statusCode()).isEqualTo(404);
		assertThat(get("../config.properties").statusCode()).isEqualTo(404);
	}
}
