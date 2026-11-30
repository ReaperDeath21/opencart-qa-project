Feature: OpenCart storefront and admin smoke tests
  Tags match the Test Case IDs in test-design/OpenCart_Manual_Test_Case_Design.xlsx

  @REG-01 @Smoke
  Scenario: Register with valid mandatory fields
    Given I open the Register page
    When I register a new customer with valid details
    Then the account created page is displayed

  @REG-06
  Scenario: Register without a first name
    Given I open the Register page
    When I register a new customer without a first name
    Then the first name error is displayed

  @REG-02
  Scenario: Register with an email that is already registered
    Given I have registered a new customer
    And I log out
    And I open the Register page
    When I register again with the same email
    Then the already registered warning is displayed

  @LOGIN-01 @Smoke
  Scenario: Log in with valid credentials
    Given I have registered a new customer
    And I log out
    And I open the Login page
    When I log in with the customer's credentials
    Then the My Account page is displayed

  @LOGIN-02
  Scenario: Log in with a wrong password
    Given I have registered a new customer
    And I log out
    And I open the Login page
    When I log in with a wrong password
    Then the login warning is displayed

  @LOGIN-06
  Scenario: Log out
    Given I have registered a new customer
    When I log out
    Then the logout page is displayed

  @BROWSE-01 @Smoke
  Scenario: Browse a category from the top menu
    Given I open the Home page
    When I open the "Cameras" menu item
    Then the "Cameras" category page is displayed

  @BROWSE-03 @Smoke
  Scenario: Search with a valid keyword
    Given I open the Home page
    When I search for "MacBook"
    Then the search results contain "MacBook"

  @BROWSE-12 @Smoke
  Scenario: Open a product page from the search results
    Given I open the Home page
    When I search for "MacBook"
    And I open the first search result
    Then the product page is displayed

  @CART-01 @Smoke
  Scenario: Add a single product to the cart
    Given I open the product page with id "40"
    When I add the product to the cart
    Then the success alert is displayed

  @CART-02
  Scenario: Add a product with quantity 3
    Given I open the product page with id "40"
    When I set the product quantity to "3"
    And I add the product to the cart
    And I open the Cart page
    Then the cart quantity is "3"

  @CART-05
  Scenario: Update the quantity from the cart page
    Given I open the product page with id "40"
    When I add the product to the cart
    And I open the Cart page
    And I change the cart quantity to "5"
    Then the success alert is displayed
    And the cart quantity is "5"

  @CART-08
  Scenario: Remove an item from the cart
    Given I open the product page with id "40"
    When I add the product to the cart
    And I open the Cart page
    And I remove the first cart item
    Then the cart is empty

  @CHK-01 @Smoke
  Scenario: Guest checkout happy path
    Given I have a product in the cart
    When I fill in the guest checkout details
    And I choose the first shipping method
    And I choose the first payment method
    And I confirm the order
    Then the order placed page is displayed

  @ADMIN-01 @Smoke
  Scenario: Admin login with valid credentials
    Given I open the Admin login page
    When I log in to Admin with the configured credentials
    Then the Admin dashboard is displayed

  @ADMIN-02
  Scenario: Admin login with a wrong password
    Given I open the Admin login page
    When I log in to Admin with a wrong password
    Then the Admin login error is displayed
