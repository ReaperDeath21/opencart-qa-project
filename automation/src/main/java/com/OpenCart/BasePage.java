package com.OpenCart;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class BasePage {
    public WebDriver driver;
    public WebDriverWait wait;
    public String baseUrl = System.getProperty("baseUrl", "https://demo.opencart.com/");

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void open(String route) {
        driver.get(baseUrl + "index.php?route=" + route + "&language=en-gb");
    }

    public WebElement find(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    public void click(By by) {
        wait.until(ExpectedConditions.elementToBeClickable(by)).click();
    }

    public void type(By by, String text) {
        WebElement element = find(by);
        element.clear();
        element.sendKeys(text);
    }

    public String text(By by) {
        return find(by).getText();
    }

    public boolean isVisible(By by) {
        try {
            return find(by).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // Alerts in OpenCart 4 are appended to <div id="alert"> after each AJAX call.
    public By alert = By.xpath("//div[@id='alert']//div[contains(@class,'alert')]");
    public By alertSuccess = By.xpath("//div[@id='alert']//div[contains(@class,'alert-success')]");
    public By alertDanger = By.xpath("//div[@id='alert']//div[contains(@class,'alert-danger')]");
    public By heading = By.xpath("//div[@id='content']//h1");

    public String alertText() {
        return text(alert);
    }
}
