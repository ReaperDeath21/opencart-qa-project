package com.OpenCart;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegisterPage extends BasePage {
    public By firstName = By.xpath("//input[@id='input-firstname']");
    public By lastName = By.xpath("//input[@id='input-lastname']");
    public By email = By.xpath("//input[@id='input-email']");
    public By telephone = By.xpath("//input[@id='input-telephone']");
    public By password = By.xpath("//input[@id='input-password']");
    public By agree = By.xpath("//form[@id='form-register']//input[@name='agree']");
    public By continueButton = By.xpath("//form[@id='form-register']//button[@type='submit']");
    public By firstNameError = By.xpath("//div[@id='error-firstname']");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public void openRegister() {
        open("account/register");
    }

    public void fill(String first, String last, String mail, String phone, String pass) {
        type(firstName, first);
        type(lastName, last);
        type(email, mail);
        type(telephone, phone);
        type(password, pass);
    }

    public void acceptPrivacyPolicy() {
        click(agree);
    }

    public void submit() {
        click(continueButton);
    }
}
