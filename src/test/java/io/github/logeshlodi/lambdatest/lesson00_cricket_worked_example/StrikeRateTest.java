package io.github.logeshlodi.lambdatest.lesson00_cricket_worked_example;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.Test;

import io.github.logeshlodi.lambdatest.lesson00_cricket_worked_example.CricketData.Batter;

/**
 * Step 1 of the worked example: test the scoreboard's arithmetic without a browser. Each row of
 * {@code data/cricket-batters.csv} is one batter, so one test method checks five batters.
 *
 * <p>Run it alone: {@code ./mvnw test -Dtest=StrikeRateTest}. It needs no browser, no internet and no
 * LambdaTest account, so CI runs it in the offline job too.
 */
public class StrikeRateTest {

	@Test(dataProvider = "batters", dataProviderClass = CricketData.class,
			description = "Step 1: the strike rate matches every batter on the scorecard")
	public void matchesTheScorecard(Batter batter) {
		assertThat(StrikeRate.of(batter.runs(), batter.balls())).as(batter.name()).hasToString(batter.strikeRate());
	}

	@Test(description = "Step 1: the strike rate is 0.0 before the first ball (no division by zero)")
	public void zeroBalls() {
		assertThat(StrikeRate.of(0, 0)).hasToString("0.0");
	}

	@Test(description = "Step 1: two sixes off six balls is a strike rate of 200.0")
	public void boundaries() {
		assertThat(StrikeRate.of(12, 6)).hasToString("200.0");
	}

	@Test(expectedExceptions = IllegalArgumentException.class, description = "Step 1: negative runs are refused")
	public void negativeRuns() {
		StrikeRate.of(-1, 10);
	}
}
