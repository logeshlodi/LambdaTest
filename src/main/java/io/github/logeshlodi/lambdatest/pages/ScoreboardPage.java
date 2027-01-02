package io.github.logeshlodi.lambdatest.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

/**
 * The worked example's live cricket scoreboard ({@code practice-site/cricket-scoreboard.html}).
 *
 * <p>Tests ask for "the score" or "bowl the next ball", and only this class knows the locators. If the
 * page's HTML changes, this class changes and the tests do not. It holds no assertions: the tests decide
 * what to check. The explicit wait comes from {@link BasePage}, with the timeout from {@code wait.seconds}.
 *
 * <p>Jan 2027 (beginner kit): new. The page exists only in this repository, so on LambdaTest it needs the
 * tunnel ({@code -Dlt.tunnel=true}); see {@code lesson00_cricket_worked_example.CricketScoreboardTest}.
 */
public class ScoreboardPage extends BasePage {

	private static final By SCORE = By.cssSelector("[data-testid='score']");
	private static final By OVERS = By.cssSelector("[data-testid='overs']");
	private static final By NEED = By.cssSelector("[data-testid='need']");
	private static final By STRIKER = By.cssSelector("[data-testid='striker']");
	private static final By BOWL = By.id("bowl");
	private static final By BALL_IN_PROGRESS = By.id("status");
	private static final By BATTING_HEADERS = By.cssSelector("#batting thead th");
	private static final By BATTING_ROWS = By.cssSelector("#batting tbody tr");
	private static final By LATEST_COMMENTARY = By.cssSelector("#commentary li:first-child");
	private static final By TEAM = By.id("team");
	private static final By SQUAD = By.cssSelector("#squad li");

	public ScoreboardPage(WebDriver driver) {
		super(driver);
	}

	public ScoreboardPage open(String url) {
		driver.get(url);
		visible(SCORE);
		return this;
	}

	public String score() {
		return driver.findElement(SCORE).getText();
	}

	public String overs() {
		return driver.findElement(OVERS).getText();
	}

	public String need() {
		return driver.findElement(NEED).getText();
	}

	/** The batter facing the next ball, for example "Rohan Iyer". */
	public String onStrike() {
		return driver.findElement(STRIKER).getText().replace("On strike: ", "");
	}

	/** False once the over is finished: the page disables the button. */
	public boolean canBowl() {
		return driver.findElement(BOWL).isEnabled();
	}

	/**
	 * Bowls one ball and waits until the page has shown it. The page takes a moment, like a real score
	 * app; the wait checks again and again instead of sleeping for a guessed time.
	 */
	public ScoreboardPage bowlNextBall() {
		String oversBefore = overs();
		clickable(BOWL).click();
		wait.until(ExpectedConditions.not(ExpectedConditions.textToBe(OVERS, oversBefore)));
		wait.until(ExpectedConditions.invisibilityOfElementLocated(BALL_IN_PROGRESS));
		return this;
	}

	/** Bowls {@code balls} balls, one after the other. */
	public ScoreboardPage bowl(int balls) {
		for (int ball = 0; ball < balls; ball++) {
			bowlNextBall();
		}
		return this;
	}

	public String latestCommentary() {
		return driver.findElement(LATEST_COMMENTARY).getText();
	}

	/**
	 * One cell of the batting card, found by the batter's name and the column's heading, so the test
	 * still works if a column is added or the rows change order.
	 */
	public String battingCell(String batter, String column) {
		List<String> headers = driver.findElements(BATTING_HEADERS).stream().map(WebElement::getText).toList();
		int index = headers.indexOf(column);
		if (index < 0) {
			throw new IllegalArgumentException("No column '" + column + "' in " + headers);
		}
		return driver.findElements(BATTING_ROWS).stream()
				.map(row -> row.findElements(By.tagName("td")))
				.filter(cells -> cells.get(0).getText().equals(batter))
				.findFirst()
				.orElseThrow(() -> new IllegalArgumentException("No batter '" + batter + "' on the card"))
				.get(index)
				.getText();
	}

	/** Chooses {@code team} in the drop-down and returns the names in its squad list. */
	public List<String> squadOf(String team) {
		new Select(visible(TEAM)).selectByVisibleText(team);
		return driver.findElements(SQUAD).stream().map(WebElement::getText).toList();
	}
}
