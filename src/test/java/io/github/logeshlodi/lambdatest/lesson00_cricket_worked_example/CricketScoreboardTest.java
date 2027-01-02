package io.github.logeshlodi.lambdatest.lesson00_cricket_worked_example;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.SkipException;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import io.github.logeshlodi.lambdatest.config.FrameworkConfig;
import io.github.logeshlodi.lambdatest.driver.DriverFactory;
import io.github.logeshlodi.lambdatest.driver.ExecutionTarget;
import io.github.logeshlodi.lambdatest.lesson00_cricket_worked_example.CricketData.Batter;
import io.github.logeshlodi.lambdatest.pages.ScoreboardPage;
import io.github.logeshlodi.lambdatest.support.BaseTest;
import io.github.logeshlodi.lambdatest.support.PracticeSite;

/**
 * Steps 2 to 6 of the worked example: the live scoreboard in a real browser.
 *
 * <p>{@link BaseTest} starts a fresh browser for every test, so the tests do not depend on each other's
 * balls. Where that browser runs is decided by the settings, not by this class: a local browser by
 * default, a Selenium Grid with {@code -Dgrid.url}, or LambdaTest when {@code LT_USERNAME} and
 * {@code LT_ACCESS_KEY} are set. The page is served from this machine by {@link PracticeSite}, so on
 * LambdaTest it needs the tunnel ({@code -Dlt.tunnel=true}); without it the class is skipped with a
 * clear reason, before any cloud browser is started.
 *
 * <p>Run it: {@code ./mvnw test -Dsuite=suites/cricket.xml}.
 */
public class CricketScoreboardTest extends BaseTest {

	@BeforeClass
	public void skipOnTheCloudWithoutTheTunnel() {
		if (DriverFactory.currentTarget() == ExecutionTarget.LAMBDATEST && !FrameworkConfig.flag("lt.tunnel")) {
			throw new SkipException("Skipped: the scoreboard page is served on this machine, and a LambdaTest browser "
					+ "can open it only through the LambdaTest Tunnel. Start the tunnel and add -Dlt.tunnel=true.");
		}
	}

	/**
	 * Opens a fresh copy of the page in this test's browser. A local variable, not a field: the suite
	 * runs test methods in parallel ({@code parallel="methods"}), and a field would be shared by them.
	 */
	private ScoreboardPage openScoreboard() {
		return new ScoreboardPage(driver()).open(PracticeSite.url("cricket-scoreboard.html"));
	}

	@Test(groups = "smoke", description = "Step 2: shows the score, the overs and what the chase needs")
	public void showsTheScore() {
		ScoreboardPage scoreboard = openScoreboard();
		assertThat(scoreboard.score()).isEqualTo("CHE 182/3");
		assertThat(scoreboard.overs()).isEqualTo("(32.0 ov)");
		assertThat(scoreboard.need()).isEqualTo("Need 69 runs from 108 balls");
		assertThat(scoreboard.onStrike()).isEqualTo("Rohan Iyer");
	}

	@Test(description = "Step 3: a FOUR off the next ball updates the score after a wait")
	public void nextBallIsAFour() {
		ScoreboardPage scoreboard = openScoreboard();
		scoreboard.bowlNextBall();

		assertThat(scoreboard.score()).isEqualTo("CHE 186/3");
		assertThat(scoreboard.overs()).isEqualTo("(32.1 ov)");
		assertThat(scoreboard.need()).isEqualTo("Need 65 runs from 107 balls");
		assertThat(scoreboard.latestCommentary()).isEqualTo("32.1 Pillai to Iyer, FOUR");
		assertThat(scoreboard.battingCell("Rohan Iyer", "R")).isEqualTo("68");
		assertThat(scoreboard.battingCell("Rohan Iyer", "4s")).isEqualTo("8");
		assertThat(scoreboard.battingCell("Rohan Iyer", "SR")).isEqualTo("115.3");
	}

	@Test(description = "Step 3: a single swaps the batters, so the next ball is to the other end")
	public void singleSwapsStrike() {
		ScoreboardPage scoreboard = openScoreboard();
		scoreboard.bowl(3);

		assertThat(scoreboard.score()).isEqualTo("CHE 187/3");
		assertThat(scoreboard.latestCommentary()).isEqualTo("32.3 Pillai to Nair, no run");
		assertThat(scoreboard.battingCell("Kabir Nair", "B")).isEqualTo("38");
		assertThat(scoreboard.onStrike()).isEqualTo("Kabir Nair");
	}

	@Test(description = "Step 3: after the sixth ball the over ends, the ends swap and the button is disabled")
	public void endOfOverSwapsStrike() {
		ScoreboardPage scoreboard = openScoreboard();
		scoreboard.bowl(6);

		assertThat(scoreboard.score()).isEqualTo("CHE 196/3");
		assertThat(scoreboard.overs()).isEqualTo("(33.0 ov)");
		assertThat(scoreboard.need()).isEqualTo("Need 55 runs from 102 balls");
		assertThat(scoreboard.latestCommentary()).isEqualTo("32.6 Pillai to Nair, 1 run");
		// Nair took a single off the last ball (swap), then the over ended (swap again): Nair faces next.
		assertThat(scoreboard.onStrike()).isEqualTo("Kabir Nair");
		assertThat(scoreboard.canBowl()).as("the Bowl next ball button after the over").isFalse();
	}

	@Test(dataProvider = "batters", dataProviderClass = CricketData.class,
			description = "Step 4: every batter on the card matches the test data")
	public void battingCardMatchesTheData(Batter batter) {
		ScoreboardPage scoreboard = openScoreboard();
		assertThat(scoreboard.battingCell(batter.name(), "R")).as(batter.name() + " runs").isEqualTo(String.valueOf(batter.runs()));
		assertThat(scoreboard.battingCell(batter.name(), "B")).as(batter.name() + " balls").isEqualTo(String.valueOf(batter.balls()));
		assertThat(scoreboard.battingCell(batter.name(), "SR")).as(batter.name() + " strike rate").isEqualTo(batter.strikeRate());
	}

	@Test(description = "Step 5: the drop-down shows the other team's squad")
	public void showsTheOtherSquad() {
		ScoreboardPage scoreboard = openScoreboard();
		assertThat(scoreboard.squadOf("Mumbai Mavericks"))
				.hasSize(5)
				.contains("Sanjay Pillai")
				.doesNotContain("Rohan Iyer");
	}
}
