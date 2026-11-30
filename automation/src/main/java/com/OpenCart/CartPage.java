package com.OpenCart;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CartPage extends BasePage {
    public By quantity = By.xpath("(//form[@id='shopping-cart']//input[@name='quantity'])[1]");
    public By updateButton = By.xpath("(//form[@id='shopping-cart']//button[contains(@formaction,'edit')])[1]");
    public By removeButton = By.xpath("(//form[@id='shopping-cart']//button[contains(@formaction,'remove')])[1]");
    public By emptyMessage = By.xpath("//div[@id='content']//p[contains(text(),'empty')]");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public void openCart() {
        open("checkout/cart");
    }

    public void updateQuantity(String value) {
        type(quantity, value);
        click(updateButton);
    }

    public String quantityValue() {
        return find(quantity).getAttribute("value");
    }

    public void removeFirstItem() {
        click(removeButton);
    }
}
