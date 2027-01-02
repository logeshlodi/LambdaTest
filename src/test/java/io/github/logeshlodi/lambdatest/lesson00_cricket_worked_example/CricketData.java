package io.github.logeshlodi.lambdatest.lesson00_cricket_worked_example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.testng.annotations.DataProvider;

/**
 * The worked example's test data: {@code src/test/resources/data/cricket-batters.csv}, one batter per
 * line. Both the test without a browser ({@link StrikeRateTest}) and the browser test
 * ({@link CricketScoreboardTest}) use it, so one file holds the expected scorecard.
 *
 * <p>TestNG has no built-in CSV source, so this class reads the file and hands each row to the test as
 * a {@link Batter}. Tests use it with {@code dataProvider = "batters", dataProviderClass = CricketData.class}.
 */
public final class CricketData {

	private static final String BATTERS = "/data/cricket-batters.csv";

	/** One line of the CSV file: a batter's runs, balls faced and strike rate on the scorecard. */
	public record Batter(String name, int runs, int balls, String strikeRate) {
	}

	private CricketData() {
	}

	/** Every batter in the file, one row each: TestNG runs the test once per row. */
	@DataProvider(name = "batters")
	public static Object[][] batters() {
		return readBatters().stream().map(batter -> new Object[] { batter }).toArray(Object[][]::new);
	}

	static List<Batter> readBatters() {
		try (InputStream in = CricketData.class.getResourceAsStream(BATTERS)) {
			if (in == null) {
				throw new IllegalStateException(BATTERS + " is not on the test classpath");
			}
			BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
			return reader.lines()
					.skip(1) // the heading line: batter,runs,balls,strikeRate
					.filter(line -> !line.isBlank())
					.map(line -> line.split(","))
					.map(cells -> new Batter(cells[0].trim(), Integer.parseInt(cells[1].trim()),
							Integer.parseInt(cells[2].trim()), cells[3].trim()))
					.toList();
		} catch (IOException e) {
			throw new UncheckedIOException("Cannot read " + BATTERS, e);
		}
	}
}
