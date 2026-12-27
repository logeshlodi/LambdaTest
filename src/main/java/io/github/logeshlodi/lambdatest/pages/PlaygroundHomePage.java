package io.github.logeshlodi.lambdatest.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** The playground's start page with its list of demo links. Each method returns the next page (fluent API). */
public class PlaygroundHomePage extends BasePage {

	private static final By SIMPLE_FORM = By.linkText("Simple Form Demo");
	private static final By SLIDERS = By.linkText("Drag & Drop Sliders");
	private static final By INPUT_FORM = By.linkText("Input Form Submit");

	public PlaygroundHomePage(WebDriver driver) {
		super(driver);
	}

	public PlaygroundHomePage open(String url) {
		driver.get(url);
		visible(SIMPLE_FORM);
		return this;
	}

	public SimpleFormPage openSimpleForm() {
		clickable(SIMPLE_FORM).click();
		return new SimpleFormPage(driver);
	}

	public SliderPage openSliders() {
		clickable(SLIDERS).click();
		return new SliderPage(driver);
	}

	public InputFormPage openInputForm() {
		clickable(INPUT_FORM).click();
		return new InputFormPage(driver);
	}
}
