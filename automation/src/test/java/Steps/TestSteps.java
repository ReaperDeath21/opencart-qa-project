package Steps;

import Base.TestCase;
import com.OpenCart.*;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;

public class TestSteps {
    public String email;
    public String password = "Passw0rd!";

    // ---------- Registration ----------
    @Given("I open the Register page")
    public void openRegisterPage() {
        new RegisterPage(TestCase.driver).openRegister();
    }

    @When("I register a new customer with valid details")
    public void registerValid() {
        email = "ahmed.test" + System.currentTimeMillis() + "@example.com";
        RegisterPage page = new RegisterPage(TestCase.driver);
        page.fill("Ahmed", "Test", email, "0123456789", password);
        page.acceptPrivacyPolicy();
        page.submit();
    }

    @When("I register a new customer without a first name")
    public void registerWithoutFirstName() {
        RegisterPage page = new RegisterPage(TestCase.driver);
        page.fill("", "Test", "ahmed.test" + System.currentTimeMillis() + "@example.com", "0123456789", password);
        page.acceptPrivacyPolicy();
        page.submit();
    }

    @Given("I have registered a new customer")
    public void haveRegisteredCustomer() {
        openRegisterPage();
        registerValid();
        accountCreatedPageDisplayed();
    }

    @When("I register again with the same email")
    public void registerAgainWithSameEmail() {
        RegisterPage page = new RegisterPage(TestCase.driver);
        page.fill("Ahmed", "Test", email, "0123456789", password);
        page.acceptPrivacyPolicy();
        page.submit();
    }

    @Then("the account created page is displayed")
    public void accountCreatedPageDisplayed() {
        RegisterPage page = new RegisterPage(TestCase.driver);
        page.wait.until(ExpectedConditions.urlContains("account/success"));
        Assert.assertTrue(page.text(page.heading).contains("Account Has Been Created"), "success heading");
    }

    @Then("the first name error is displayed")
    public void firstNameErrorDisplayed() {
        RegisterPage page = new RegisterPage(TestCase.driver);
        Assert.assertTrue(page.isVisible(page.firstNameError), "first name error visible");
        Assert.assertFalse(page.text(page.firstNameError).isEmpty(), "first name error text");
    }

    @Then("the already registered warning is displayed")
    public void alreadyRegisteredWarningDisplayed() {
        RegisterPage page = new RegisterPage(TestCase.driver);
        Assert.assertTrue(page.alertText().contains("already registered"), "duplicate email warning");
    }

    // ---------- Login / logout ----------
    @Given("I open the Login page")
    public void openLoginPage() {
        new LoginPage(TestCase.driver).openLogin();
    }

    @When("I log in with the customer's credentials")
    public void loginWithCustomer() {
        new LoginPage(TestCase.driver).login(email, password);
    }

    @When("I log in with a wrong password")
    public void loginWithWrongPassword() {
        new LoginPage(TestCase.driver).login(email, "WrongPass1");
    }

    @When("I log out")
    public void logOut() {
        new HomePage(TestCase.driver).logout();
    }

    @Then("the My Account page is displayed")
    public void myAccountPageDisplayed() {
        LoginPage page = new LoginPage(TestCase.driver);
        page.wait.until(ExpectedConditions.urlContains("account/account"));
        Assert.assertTrue(page.text(page.heading).contains("My Account"), "My Account heading");
    }

    @Then("the login warning is displayed")
    public void loginWarningDisplayed() {
        LoginPage page = new LoginPage(TestCase.driver);
        Assert.assertTrue(page.text(page.alertDanger).contains("No match"), "login warning");
    }

    @Then("the logout page is displayed")
    public void logoutPageDisplayed() {
        HomePage page = new HomePage(TestCase.driver);
        page.wait.until(ExpectedConditions.urlContains("account/logout"));
        Assert.assertTrue(page.text(page.heading).contains("Logout"), "logout heading");
    }

    // ---------- Browsing and search ----------
    @Given("I open the Home page")
    public void openHomePage() {
        new HomePage(TestCase.driver).openHome();
    }

    @When("I open the {string} menu item")
    public void openMenuItem(String name) {
        new HomePage(TestCase.driver).openMenuItem(name);
    }

    @Then("the {string} category page is displayed")
    public void categoryPageDisplayed(String name) {
        HomePage page = new HomePage(TestCase.driver);
        page.wait.until(ExpectedConditions.urlContains("product/category"));
        Assert.assertEquals(page.text(page.heading), name);
    }

    @When("I search for {string}")
    public void searchFor(String keyword) {
        new HomePage(TestCase.driver).search(keyword);
    }

    @Then("the search results contain {string}")
    public void searchResultsContain(String keyword) {
        HomePage page = new HomePage(TestCase.driver);
        page.find(page.firstResultName);
        boolean found = false;
        for (WebElement result : TestCase.driver.findElements(page.resultNames)) {
            if (result.getText().contains(keyword)) {
                found = true;
            }
        }
        Assert.assertTrue(found, "result containing " + keyword);
    }

    @When("I open the first search result")
    public void openFirstSearchResult() {
        HomePage page = new HomePage(TestCase.driver);
        page.find(page.firstResultName);
        page.openFirstResult();
    }

    @Then("the product page is displayed")
    public void productPageDisplayed() {
        ProductPage page = new ProductPage(TestCase.driver);
        page.wait.until(ExpectedConditions.urlContains("product/product"));
        Assert.assertTrue(page.isVisible(page.addToCart), "Add to Cart button visible");
    }

    // ---------- Cart ----------
    @Given("I open the product page with id {string}")
    public void openProductPage(String productId) {
        new ProductPage(TestCase.driver).openProduct(productId);
    }

    @When("I set the product quantity to {string}")
    public void setProductQuantity(String value) {
        new ProductPage(TestCase.driver).setQuantity(value);
    }

    @When("I add the product to the cart")
    public void addProductToCart() {
        new ProductPage(TestCase.driver).addToCart();
    }

    @When("I open the Cart page")
    public void openCartPage() {
        new CartPage(TestCase.driver).openCart();
    }

    @When("I change the cart quantity to {string}")
    public void changeCartQuantity(String value) {
        new CartPage(TestCase.driver).updateQuantity(value);
    }

    @When("I remove the first cart item")
    public void removeFirstCartItem() {
        new CartPage(TestCase.driver).removeFirstItem();
    }

    @Then("the success alert is displayed")
    public void successAlertDisplayed() {
        BasePage page = new BasePage(TestCase.driver);
        Assert.assertTrue(page.text(page.alertSuccess).contains("Success"), "success alert");
    }

    @Then("the cart quantity is {string}")
    public void cartQuantityIs(String expected) {
        Assert.assertEquals(new CartPage(TestCase.driver).quantityValue(), expected);
    }

    @Then("the cart is empty")
    public void cartIsEmpty() {
        CartPage page = new CartPage(TestCase.driver);
        Assert.assertTrue(page.isVisible(page.emptyMessage), "empty cart message");
    }

    // ---------- Guest checkout ----------
    @Given("I have a product in the cart")
    public void haveProductInCart() {
        openProductPage("40");
        addProductToCart();
        successAlertDisplayed();
    }

    @When("I fill in the guest checkout details")
    public void fillGuestCheckoutDetails() {
        CheckoutPage page = new CheckoutPage(TestCase.driver);
        page.openCheckout();
        page.fillGuestDetails("Ahmed", "Test", "ahmed.guest" + System.currentTimeMillis() + "@example.com",
                "0123456789", "12 Test Street", "Cairo", "11511");
    }

    @And("I choose the first shipping method")
    public void chooseShippingMethod() {
        new CheckoutPage(TestCase.driver).chooseFirstShippingMethod();
    }

    @And("I choose the first payment method")
    public void choosePaymentMethod() {
        new CheckoutPage(TestCase.driver).chooseFirstPaymentMethod();
    }

    @And("I confirm the order")
    public void confirmOrder() {
        new CheckoutPage(TestCase.driver).placeOrder();
    }

    @Then("the order placed page is displayed")
    public void orderPlacedPageDisplayed() {
        CheckoutPage page = new CheckoutPage(TestCase.driver);
        page.wait.until(ExpectedConditions.urlContains("checkout/success"));
        Assert.assertTrue(page.text(page.heading).toLowerCase().contains("placed"), "order placed heading");
    }

    // ---------- Admin ----------
    @Given("I open the Admin login page")
    public void openAdminLoginPage() {
        new AdminPage(TestCase.driver).openAdmin();
    }

    @When("I log in to Admin with the configured credentials")
    public void adminLoginValid() {
        new AdminPage(TestCase.driver).login(System.getProperty("adminUser", "demo"), System.getProperty("adminPass", "demo"));
    }

    @When("I log in to Admin with a wrong password")
    public void adminLoginInvalid() {
        new AdminPage(TestCase.driver).login(System.getProperty("adminUser", "demo"), "wrong-password");
    }

    @Then("the Admin dashboard is displayed")
    public void adminDashboardDisplayed() {
        AdminPage page = new AdminPage(TestCase.driver);
        page.wait.until(ExpectedConditions.urlContains("user_token"));
        Assert.assertTrue(TestCase.driver.getCurrentUrl().contains("common/dashboard"), "dashboard route");
    }

    @Then("the Admin login error is displayed")
    public void adminLoginErrorDisplayed() {
        AdminPage page = new AdminPage(TestCase.driver);
        Assert.assertTrue(page.isVisible(page.alert), "admin login error");
    }
}
