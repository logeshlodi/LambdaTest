package io.github.logeshlodi.lambdatest.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

/** "Drag & Drop Sliders": range inputs, each followed by an output that shows its value. */
public class SliderPage extends BasePage {

	// The output that shows the value has an id; the slider is the range input just before it.
	private static final By OUTPUT_15 = By.id("rangeSuccess");
	private static final By SLIDER_15 = By.xpath("//output[@id='rangeSuccess']/preceding-sibling::input[@type='range']");

	public SliderPage(WebDriver driver) {
		super(driver);
	}

	public int value() {
		return Integer.parseInt(visible(OUTPUT_15).getText().trim());
	}

	/** Moves the slider that starts at 15 by dragging only. Where it lands depends on the browser and width. */
	public SliderPage dragBy(int pixels) {
		new Actions(driver).dragAndDropBy(visible(SLIDER_15), pixels, 0).perform();
		return this;
	}

	/**
	 * Moves the slider that starts at 15 to exactly {@code target}: a drag to about the right place,
	 * then arrow keys. This is how to handle sliders reliably on any browser and window size.
	 */
	public SliderPage moveTo(int target) {
		WebElement slider = visible(SLIDER_15);
		int min = Integer.parseInt(slider.getDomProperty("min"));
		int max = Integer.parseInt(slider.getDomProperty("max"));
		if (target < min || target > max) {
			throw new IllegalArgumentException(target + " is outside " + min + ".." + max);
		}
		// Actions press the middle of the element, which is the middle of the range.
		double middle = (min + max) / 2.0;
		dragBy((int) Math.round((target - middle) / (max - min) * slider.getRect().getWidth() * 0.9));
		for (int presses = 0; presses < max - min && value() != target; presses++) {
			slider.sendKeys(value() < target ? Keys.ARROW_RIGHT : Keys.ARROW_LEFT);
		}
		return this;
	}
}
