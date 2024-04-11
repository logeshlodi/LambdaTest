package com.webdriver.manager;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
//import org.openqa.selenium.opera.OperaDriver;

import io.github.bonigarcia.wdm.WebDriverManager;

public class DriverManager {
	
	public static WebDriver driver = null;
	
	public static void launcdDriver() throws IOException {
		FileInputStream stream = new FileInputStream("./config.properties");
		Properties properties = new Properties();
		properties.load(stream);

		String APP_URL = properties.getProperty("APP_URL");
		DriverManager.getDriver().get(APP_URL);
	}

	
	public static void launchBrowser() throws IOException {
		
		FileInputStream stream = new FileInputStream("./config.properties");
		Properties properties = new Properties();
		properties.load(stream);

		String BROWSER = properties.getProperty("BROWSER");

		try {
			
			switch (BROWSER) {
			case "chrome":
				WebDriverManager.chromedriver().setup();
				driver = new ChromeDriver();
				driver.manage().window().maximize();
				break;
			case "firefox":
				WebDriverManager.firefoxdriver().setup();
				driver = new FirefoxDriver();
				driver.manage().window().maximize();
				break;
			case "opera":
				WebDriverManager.operadriver().setup();
				//driver = new OperaDriver();
				driver.manage().window().maximize();
				break;
			case "edge":
				WebDriverManager.edgedriver().setup();
				driver = new EdgeDriver();
				driver.manage().window().maximize();
				break;
			default:
				WebDriverManager.chromedriver().setup();
				driver = new ChromeDriver();
				driver.manage().window().maximize();
				break;
			}

		} 
		catch (Exception e) {
			e.printStackTrace();
		}
	}
		
		public static WebDriver getDriver( ) {
			return driver;
		}

}
