package com.page_objects;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import com.webdriver.manager.DriverManager;

public class DragDropSliders {

	WebDriver driver = DriverManager.getDriver();

	private static DragDropSliders DragInstance;

	private DragDropSliders() {

	}

	public static DragDropSliders getInstance() {

		if (DragInstance == null) {
			DragInstance = new DragDropSliders();
		}
		return DragInstance;

	}

	// Using Page Factory
	@FindBy(linkText = "Drag & Drop Sliders")
	public static WebElement DRAGFORM;
	@FindBy(xpath = "//input[@value='15']")
	public static WebElement DRAGSLIDER;
	@FindBy(xpath = "//input[@value='15']/following::output")
	public static WebElement DROPSLIDER;

}