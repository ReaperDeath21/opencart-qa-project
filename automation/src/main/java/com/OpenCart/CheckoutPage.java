package com.OpenCart;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

public class CheckoutPage extends BasePage {
    public By guestOption = By.xpath("//input[@id='input-guest']");
    public By firstName = By.xpath("//input[@id='input-firstname']");
    public By lastName = By.xpath("//input[@id='input-lastname']");
    public By email = By.xpath("//input[@id='input-email']");
    public By telephone = By.xpath("//input[@id='input-telephone']");
    public By shippingFirstName = By.xpath("//input[@id='input-shipping-firstname']");
    public By shippingLastName = By.xpath("//input[@id='input-shipping-lastname']");
    public By shippingAddress = By.xpath("//input[@id='input-shipping-address-1']");
    public By shippingCity = By.xpath("//input[@id='input-shipping-city']");
    public By shippingPostcode = By.xpath("//input[@id='input-shipping-postcode']");
    public By shippingZone = By.xpath("//select[@id='input-shipping-zone']");
    public By zoneSecondOption = By.xpath("//select[@id='input-shipping-zone']/option[2]");
    public By registerButton = By.xpath("//button[@id='button-register']");
    public By chooseShipping = By.xpath("//button[@id='button-shipping-methods']");
    public By firstShippingRadio = By.xpath("(//div[@id='modal-shipping']//input[@type='radio'])[1]");
    public By confirmShipping = By.xpath("//button[@id='button-shipping-method']");
    public By choosePayment = By.xpath("//button[@id='button-payment-methods']");
    public By firstPaymentRadio = By.xpath("(//div[@id='modal-payment']//input[@type='radio'])[1]");
    public By confirmPayment = By.xpath("//button[@id='button-payment-method']");
    public By agreeTerms = By.xpath("//input[@id='input-checkout-agree']");
    public By confirmOrder = By.xpath("//button[@id='button-confirm']");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    public void openCheckout() {
        open("checkout/checkout");
    }

    public void fillGuestDetails(String first, String last, String mail, String phone,
                                 String address, String city, String postcode) {
        click(guestOption);
        type(firstName, first);
        type(lastName, last);
        type(email, mail);
        type(telephone, phone);
        type(shippingFirstName, first);
        type(shippingLastName, last);
        type(shippingAddress, address);
        type(shippingCity, city);
        type(shippingPostcode, postcode);
        // zones load by AJAX after the country is set; wait for a real option, then pick it
        wait.until(org.openqa.selenium.support.ui.ExpectedConditions.presenceOfElementLocated(zoneSecondOption));
        new Select(find(shippingZone)).selectByIndex(1);
        click(registerButton);
    }

    public void chooseFirstShippingMethod() {
        click(chooseShipping);
        click(firstShippingRadio);
        click(confirmShipping);
    }

    public void chooseFirstPaymentMethod() {
        click(choosePayment);
        click(firstPaymentRadio);
        if (!driver.findElements(agreeTerms).isEmpty()) {
            click(agreeTerms);
        }
        click(confirmPayment);
    }

    public void placeOrder() {
        click(confirmOrder);
    }
}
