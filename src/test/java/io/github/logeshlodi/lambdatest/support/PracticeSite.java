package io.github.logeshlodi.lambdatest.support;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.util.Map;

import io.github.logeshlodi.lambdatest.config.FrameworkConfig;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/**
 * Serves the local copy of the playground pages ({@code src/test/resources/practice-site}) over
 * HTTP with the JDK's built-in web server.
 *
 * <p>Why a local copy: demo sites change and go away, and CI should not fail because of someone
 * else's site. The pages keep the live playground's link texts, ids, names and labels, so the same
 * test runs against both. Why HTTP and not a {@code file://} path: a browser on a Selenium Grid or
 * behind a LambdaTest Tunnel cannot open a file on your disk, but it can open a URL.
 *
 * <p>One server is shared by every test in the JVM (the suite runs its tests in parallel), started
 * on first use on a free port. By default it listens on 127.0.0.1 only. For a Grid in Docker
 * Desktop (Windows, macOS), where containers cannot reach the host's loopback address, run with
 * {@code -Dpractice.bind=0.0.0.0 -Dpractice.host=host.docker.internal}.
 */
public final class PracticeSite {

	private static final Map<String, String> TYPES = Map.of(".html", "text/html; charset=utf-8", ".css",
			"text/css; charset=utf-8", ".js", "text/javascript; charset=utf-8", ".txt", "text/plain; charset=utf-8",
			".png", "image/png", ".jpg", "image/jpeg");

	/** "admin:admin" in Base64: the demo login the-internet.herokuapp.com/basic_auth prints. */
	private static final String BASIC_AUTH = "Basic YWRtaW46YWRtaW4=";

	private static HttpServer server;

	private PracticeSite() {
	}

	/** The address of the home page, for example http://127.0.0.1:41234/index.html. */
	public static synchronized String homeUrl() {
		return url("index.html");
	}

	/**
	 * The address of any local page, for example {@code url("theinternet/checkboxes.html")}. Lesson 7
	 * (every common control) keeps one folder per live site: {@code theinternet/}, {@code seleniumdev/},
	 * {@code jqueryui/}, {@code letcode/}.
	 */
	public static synchronized String url(String path) {
		if (server == null) {
			server = start(FrameworkConfig.get("practice.bind", "127.0.0.1"));
		}
		return "http://" + FrameworkConfig.get("practice.host", "127.0.0.1") + ":" + server.getAddress().getPort()
				+ "/" + path;
	}

	private static HttpServer start(String host) {
		try {
			HttpServer started = HttpServer.create(new InetSocketAddress(host, 0), 0);
			started.createContext("/", PracticeSite::serve);
			started.start();
			Runtime.getRuntime().addShutdownHook(new Thread(() -> started.stop(0)));
			return started;
		} catch (IOException e) {
			throw new UncheckedIOException("Cannot start the practice site on " + host, e);
		}
	}

	private static void serve(HttpExchange exchange) throws IOException {
		String path = exchange.getRequestURI().getPath();
		if (path.equals("/")) {
			path = "/index.html";
		}
		if (path.contains("basic_auth") && !BASIC_AUTH.equals(exchange.getRequestHeaders().getFirst("Authorization"))) {
			// Lesson 7: the copy of the-internet's basic_auth page asks for its demo login, like the live site.
			exchange.getResponseHeaders().set("WWW-Authenticate", "Basic realm=\"Restricted Area\"");
			exchange.sendResponseHeaders(401, -1);
			exchange.close();
			return;
		}
		byte[] body = path.contains("..") ? null : read("practice-site" + path);
		if (body == null) {
			exchange.sendResponseHeaders(404, -1);
			exchange.close();
			return;
		}
		String extension = path.contains(".") ? path.substring(path.lastIndexOf('.')) : "";
		exchange.getResponseHeaders().set("Content-Type", TYPES.getOrDefault(extension, "application/octet-stream"));
		exchange.sendResponseHeaders(200, body.length);
		try (OutputStream out = exchange.getResponseBody()) {
			out.write(body);
		}
	}

	private static byte[] read(String resource) throws IOException {
		try (InputStream in = PracticeSite.class.getClassLoader().getResourceAsStream(resource)) {
			return in == null ? null : in.readAllBytes();
		}
	}
}
