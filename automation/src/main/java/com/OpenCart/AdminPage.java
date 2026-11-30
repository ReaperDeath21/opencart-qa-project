package com.OpenCart;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AdminPage extends BasePage {
    public By username = By.xpath("//input[@id='input-username']");
    public By password = By.xpath("//input[@id='input-password']");
    public By loginButton = By.xpath("//form[@id='form-login']//button[@type='submit']");

    public AdminPage(WebDriver driver) {
        super(driver);
    }

    public void openAdmin() {
        driver.get(baseUrl + "admin/");
    }

    public void login(String user, String pass) {
        type(username, user);
        type(password, pass);
        click(loginButton);
    }
}
