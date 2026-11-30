package com.OpenCart;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {
    public By searchBox = By.xpath("//div[@id='search']//input[@name='search']");
    public By searchButton = By.xpath("//div[@id='search']//button");
    public By accountMenu = By.xpath("//div[@id='top']//i[contains(@class,'fa-user')]/ancestor::a");
    public By logoutLink = By.xpath("//div[@id='top']//a[contains(@href,'account/logout')]");
    public By firstResultName = By.xpath("(//div[@class='product-thumb']//h4/a)[1]");
    public By resultNames = By.xpath("//div[@class='product-thumb']//h4/a");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void openHome() {
        open("common/home");
    }

    public void openMenuItem(String name) {
        click(By.xpath("//nav[@id='menu']//a[normalize-space()='" + name + "']"));
    }

    public void search(String keyword) {
        type(searchBox, keyword);
        click(searchButton);
    }

    public void openFirstResult() {
        click(firstResultName);
    }

    public void logout() {
        click(accountMenu);
        click(logoutLink);
    }
}
