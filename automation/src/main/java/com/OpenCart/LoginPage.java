package com.OpenCart;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {
    public By email = By.xpath("//form[@id='form-login']//input[@id='input-email']");
    public By password = By.xpath("//form[@id='form-login']//input[@id='input-password']");
    public By loginButton = By.xpath("//form[@id='form-login']//button[@type='submit']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void openLogin() {
        open("account/login");
    }

    public void login(String mail, String pass) {
        type(email, mail);
        type(password, pass);
        click(loginButton);
    }
}
