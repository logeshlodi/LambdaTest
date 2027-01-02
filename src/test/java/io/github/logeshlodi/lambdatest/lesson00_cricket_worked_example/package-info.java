/**
 * The worked example for beginners: a live cricket scoreboard
 * ({@code src/test/resources/practice-site/cricket-scoreboard.html}), tested step by step.
 *
 * <p>Read it with {@code docs/learning/worked-example-cricket.md}. It uses one idea from each stage of
 * the learning order: a plain Java check ({@link io.github.logeshlodi.lambdatest.lesson00_cricket_worked_example.StrikeRate}),
 * test data from a CSV file through a TestNG {@code @DataProvider} ({@link io.github.logeshlodi.lambdatest.lesson00_cricket_worked_example.CricketData}),
 * locators, an explicit wait for the next ball, a table read by column name, a drop-down, a page
 * object ({@code pages.ScoreboardPage}) and one test that runs unchanged on a local browser, a Selenium
 * Grid or LambdaTest. The teams and players are made up.
 *
 * <p>Run it: {@code ./mvnw test -Dsuite=suites/cricket.xml}. Step 1 alone, with no browser:
 * {@code ./mvnw test -Dtest=StrikeRateTest}.
 */
package io.github.logeshlodi.lambdatest.lesson00_cricket_worked_example;
