package com.OpenCart;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ProductPage extends BasePage {
    public By quantity = By.xpath("//input[@id='input-quantity']");
    public By addToCart = By.xpath("//button[@id='button-cart']");

    public ProductPage(WebDriver driver) {
        super(driver);
    }

    public void openProduct(String productId) {
        open("product/product&product_id=" + productId);
    }

    public void setQuantity(String value) {
        type(quantity, value);
    }

    public void addToCart() {
        click(addToCart);
    }
}
