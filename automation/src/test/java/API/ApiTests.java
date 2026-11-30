package API;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static io.restassured.RestAssured.given;

/**
 * API-xx methods match test-design/OpenCart_API_Test_Case_Design.xlsx.
 * Storefront tests run against the public demo or a local instance.
 * System API tests (API-31..40) need: -DapiKey=<key> -DapiUser=<user> and the caller IP allow-listed.
 */
public class ApiTests {
    public static final String BASE = System.getProperty("baseUrl", "https://demo.opencart.com/");
    public static final String SEP = System.getProperty("sep", ".");
    public static final String API_USER = System.getProperty("apiUser", "Default");
    public static final String API_KEY = System.getProperty("apiKey", "");
    public static final String ORDER_ID = System.getProperty("orderId", "");
    public static final String PASSWORD = "Passw0rd!";

    public Map<String, String> cookies = new HashMap<>();

    @BeforeMethod
    public void newSession() {
        cookies = new HashMap<>();
    }

    // ---------- helpers ----------
    public String url(String route) {
        return BASE + "index.php?route=" + route.replace(".", SEP) + "&language=en-gb&store_id=0";
    }

    public Response post(String route, String... keyValues) {
        RequestSpecification spec = given().cookies(cookies);
        for (int i = 0; i < keyValues.length; i += 2) {
            spec.formParam(keyValues[i], keyValues[i + 1]);
        }
        Response response = spec.post(url(route));
        cookies.putAll(response.getCookies());
        return response;
    }

    public Response get(String route, String... keyValues) {
        RequestSpecification spec = given().cookies(cookies);
        for (int i = 0; i < keyValues.length; i += 2) {
            spec.queryParam(keyValues[i], keyValues[i + 1]);
        }
        Response response = spec.get(url(route));
        cookies.putAll(response.getCookies());
        return response;
    }

    public JsonPath json(Response response) {
        return JsonPath.from(response.asString());
    }

    public String uniqueEmail() {
        return "qa" + System.currentTimeMillis() + "@example.com";
    }

    public String[] registration(String email, String password, String agree) {
        return new String[]{"customer_group_id", "1", "firstname", "Ahmed", "lastname", "Test", "email", email,
                "telephone", "0123456789", "password", password, "agree", agree, "newsletter", "0"};
    }

    public String registerAndLogout() {
        String email = uniqueEmail();
        post("account/register.register", registration(email, PASSWORD, "1"));
        cookies.clear();
        return email;
    }

    public void assertOk(Response response) {
        Assert.assertEquals(response.getStatusCode(), 200, "HTTP status");
    }

    public String cartKey() {
        Matcher matcher = Pattern.compile("name=\"key\" value=\"(\\d+)\"").matcher(get("checkout/cart.list").asString());
        Assert.assertTrue(matcher.find(), "cart key present in cart list");
        return matcher.group(1);
    }

    public void requireApiKey() {
        if (API_KEY.isEmpty()) {
            throw new SkipException("System API tests need -DapiKey (local instance with an allow-listed IP)");
        }
    }

    public void apiLogin() {
        requireApiKey();
        Response response = post("api/account/login", "username", API_USER, "key", API_KEY);
        String token = json(response).getString("api_token");
        Assert.assertNotNull(token, "api_token");
        cookies.clear();
        cookies.put("OCSESSID", token);
    }

    // ---------- Account and authentication ----------
    @Test(description = "API-01 Login succeeds with valid credentials")
    public void api01() {
        String email = registerAndLogout();
        Response r = post("account/login.login", "email", email, "password", PASSWORD);
        assertOk(r);
        Assert.assertTrue(json(r).getString("redirect").contains("account/account"), "redirect to account");
        Assert.assertNull(json(r).get("error"), "no error");
    }

    @Test(description = "API-02 Login is rejected with a wrong password")
    public void api02() {
        String email = registerAndLogout();
        Response r = post("account/login.login", "email", email, "password", "WrongPass1");
        assertOk(r);
        Assert.assertNotNull(json(r).get("error.warning"), "error.warning");
        Assert.assertNull(json(r).get("redirect"), "no redirect");
    }

    @Test(description = "API-03 Login is rejected with empty credentials")
    public void api03() {
        Response r = post("account/login.login", "email", "", "password", "");
        assertOk(r);
        Assert.assertNotNull(json(r).get("error.warning"), "error.warning");
        Assert.assertNull(json(r).get("redirect"), "no redirect");
    }

    @Test(description = "API-04 Registration succeeds with valid data")
    public void api04() {
        Response r = post("account/register.register", registration(uniqueEmail(), PASSWORD, "1"));
        assertOk(r);
        Assert.assertTrue(json(r).getString("redirect").contains("account/success"), "redirect to success");
        Assert.assertNull(json(r).get("error"), "no error");
    }

    @Test(description = "API-05 Registration rejects a duplicate email")
    public void api05() {
        String email = registerAndLogout();
        Response r = post("account/register.register", registration(email, PASSWORD, "1"));
        assertOk(r);
        Assert.assertNotNull(json(r).get("error.warning"), "error.warning");
    }

    @Test(description = "API-06 Registration rejects a malformed email")
    public void api06() {
        Response r = post("account/register.register", registration("user@", PASSWORD, "1"));
        assertOk(r);
        Assert.assertNotNull(json(r).get("error.email"), "error.email");
    }

    @Test(description = "API-07 Registration rejects a 3-character password")
    public void api07() {
        Response r = post("account/register.register", registration(uniqueEmail(), "abc", "1"));
        assertOk(r);
        Assert.assertNotNull(json(r).get("error.password"), "error.password");
    }

    @Test(description = "API-08 Registration rejects a 41-character password")
    public void api08() {
        Response r = post("account/register.register", registration(uniqueEmail(), "a".repeat(41), "1"));
        assertOk(r);
        Assert.assertNotNull(json(r).get("error.password"), "error.password");
    }

    @Test(description = "API-09 Registration requires the privacy agreement")
    public void api09() {
        Response r = post("account/register.register", registration(uniqueEmail(), PASSWORD, "0"));
        assertOk(r);
        Assert.assertNotNull(json(r).get("error.warning"), "error.warning");
    }

    @Test(description = "API-10 Account edit requires a session")
    public void api10() {
        Response r = post("account/edit.save", registration(uniqueEmail(), PASSWORD, "1"));
        assertOk(r);
        Assert.assertTrue(json(r).getString("redirect").contains("account/login"), "redirect to login");
    }

    @Test(description = "API-11 Password change requires a session")
    public void api11() {
        Response r = post("account/password.save", "password", PASSWORD, "confirm", PASSWORD);
        assertOk(r);
        Assert.assertTrue(json(r).getString("redirect").contains("account/login"), "redirect to login");
    }

    @Test(description = "API-12 Password change rejects a mismatched confirm")
    public void api12() {
        post("account/register.register", registration(uniqueEmail(), PASSWORD, "1"));
        Response r = post("account/password.save", "password", "NewPassw0rd!", "confirm", "Different1!");
        assertOk(r);
        Assert.assertNotNull(json(r).get("error.confirm"), "error.confirm");
    }

    // ---------- Cart ----------
    @Test(description = "API-13 Add a valid product to the cart")
    public void api13() {
        Response r = post("checkout/cart.add", "product_id", "40", "quantity", "1");
        assertOk(r);
        Assert.assertNotNull(json(r).get("success"), "success");
        Assert.assertNull(json(r).get("error"), "no error");
    }

    @Test(description = "API-14 Add a non-existent product is rejected")
    public void api14() {
        Response r = post("checkout/cart.add", "product_id", "999999", "quantity", "1");
        assertOk(r);
        Assert.assertNotNull(json(r).get("error.warning"), "error.warning");
    }

    @Test(description = "API-15 A required option is enforced")
    public void api15() {
        Response r = post("checkout/cart.add", "product_id", "42", "quantity", "1");
        assertOk(r);
        Assert.assertTrue(r.asString().contains("option_"), "an option_<id> error key");
        Assert.assertNull(json(r).get("success"), "product not added");
    }

    @Test(description = "API-16 Zero, negative and non-numeric quantities never cause a server error")
    public void api16() {
        for (String quantity : new String[]{"-1", "0", "abc"}) {
            Response r = post("checkout/cart.add", "product_id", "40", "quantity", quantity);
            Assert.assertTrue(r.getStatusCode() < 500, "quantity " + quantity + " -> " + r.getStatusCode());
        }
    }

    @Test(description = "API-17 The cart list shows the added product and its key")
    public void api17() {
        post("checkout/cart.add", "product_id", "40", "quantity", "1");
        Assert.assertFalse(cartKey().isEmpty(), "cart key");
    }

    @Test(description = "API-18 Edit a cart line quantity")
    public void api18() {
        post("checkout/cart.add", "product_id", "40", "quantity", "1");
        Response r = post("checkout/cart.edit", "key", cartKey(), "quantity", "3");
        assertOk(r);
        Assert.assertNotNull(json(r).get("success"), "success");
    }

    @Test(description = "API-19 Remove a cart line")
    public void api19() {
        post("checkout/cart.add", "product_id", "40", "quantity", "1");
        Response r = post("checkout/cart.remove", "key", cartKey(), "quantity", "1");
        assertOk(r);
        Assert.assertNotNull(json(r).get("success"), "success");
        Assert.assertFalse(get("checkout/cart.list").asString().contains("name=\"key\""), "cart is empty");
    }

    @Test(description = "API-20 Removing an invalid cart key never causes a server error")
    public void api20() {
        Response r = post("checkout/cart.remove", "key", "999999");
        Assert.assertTrue(r.getStatusCode() < 500, "status " + r.getStatusCode());
    }

    // ---------- Catalog ----------
    @Test(description = "API-21 A product page loads for a valid id")
    public void api21() {
        Response r = get("product/product", "product_id", "40");
        assertOk(r);
        Assert.assertTrue(r.asString().contains("id=\"button-cart\""), "Add to Cart button");
    }

    @Test(description = "API-22 A product page with an invalid id causes no server error")
    public void api22() {
        Response r = get("product/product", "product_id", "999999");
        Assert.assertTrue(r.getStatusCode() < 500, "status " + r.getStatusCode());
        Assert.assertFalse(r.asString().toLowerCase().contains("fatal error"), "no fatal error text");
    }

    @Test(description = "API-23 Search returns matching products")
    public void api23() {
        Response r = get("product/search", "search", "MacBook");
        assertOk(r);
        Assert.assertTrue(r.asString().contains("MacBook"), "MacBook in results");
    }

    @Test(description = "API-24 Search with no matches returns no product tiles")
    public void api24() {
        Response r = get("product/search", "search", "zzxynotaproduct");
        assertOk(r);
        Assert.assertFalse(r.asString().contains("class=\"product-thumb"), "no product tiles");
    }

    @Test(description = "API-25 Search with an injection-style string leaks no SQL error")
    public void api25() {
        Response r = get("product/search", "search", "' OR '1'='1");
        assertOk(r);
        String body = r.asString().toLowerCase();
        Assert.assertFalse(body.contains("sql syntax") || body.contains("mysqli"), "no SQL error text");
    }

    @Test(description = "API-26 Category listing loads")
    public void api26() {
        Response r = get("product/category", "path", "18");
        assertOk(r);
        Assert.assertTrue(r.asString().contains("Laptops"), "category name");
    }

    @Test(description = "API-27 Sort and limit parameters are honored")
    public void api27() {
        Response r = get("product/category", "path", "18", "sort", "p.price", "order", "ASC", "limit", "25");
        assertOk(r);
        int tiles = r.asString().split("class=\"product-thumb", -1).length - 1;
        Assert.assertTrue(tiles <= 25, "tiles " + tiles);
    }

    // ---------- Wishlist ----------
    @Test(description = "API-28 Add to the wishlist when logged in")
    public void api28() {
        post("account/register.register", registration(uniqueEmail(), PASSWORD, "1"));
        Response r = post("account/wishlist.add", "product_id", "40");
        assertOk(r);
        Assert.assertNotNull(json(r).get("success"), "success");
        Assert.assertNull(json(r).get("error"), "no error");
    }

    @Test(description = "API-29 A guest wishlist add prompts for login")
    public void api29() {
        Response r = post("account/wishlist.add", "product_id", "40");
        assertOk(r);
        Assert.assertTrue(json(r).getString("success").contains("account/login"), "login prompt");
    }

    @Test(description = "API-30 Remove from the wishlist")
    public void api30() {
        post("account/register.register", registration(uniqueEmail(), PASSWORD, "1"));
        post("account/wishlist.add", "product_id", "40");
        Response r = post("account/wishlist.remove", "product_id", "40");
        assertOk(r);
        Assert.assertNotNull(json(r).get("success"), "success");
    }

    // ---------- System API (local instance, API key and allow-listed IP) ----------
    @Test(description = "API-31 System API login with a valid key")
    public void api31() {
        requireApiKey();
        Response r = post("api/account/login", "username", API_USER, "key", API_KEY);
        assertOk(r);
        Assert.assertNotNull(json(r).get("success"), "success");
        Assert.assertNotNull(json(r).get("api_token"), "api_token");
    }

    @Test(description = "API-32 System API login with a wrong key")
    public void api32() {
        requireApiKey();
        Response r = post("api/account/login", "username", API_USER, "key", "wrong-key");
        Assert.assertNotNull(json(r).get("error"), "error");
        Assert.assertNull(json(r).get("api_token"), "no api_token");
    }

    @Test(description = "API-33 System API login without credentials")
    public void api33() {
        requireApiKey();
        Response r = post("api/account/login", "username", "", "key", "");
        Assert.assertNotNull(json(r).get("error"), "error");
        Assert.assertNull(json(r).get("api_token"), "no api_token");
    }

    @Test(description = "API-35 Protected API routes need an API session")
    public void api35() {
        requireApiKey();
        Response r = post("api/sale/cart.add", "product_id", "40", "quantity", "1");
        Assert.assertFalse(r.asString().contains("\"success\""), "no success without an API session");
    }

    @Test(description = "API-36 System API cart add")
    public void api36() {
        apiLogin();
        Response r = post("api/sale/cart.add", "product_id", "40", "quantity", "2");
        assertOk(r);
        Assert.assertNotNull(json(r).get("success"), "success");
    }

    @Test(description = "API-37 System API cart edit and remove")
    public void api37() {
        apiLogin();
        post("api/sale/cart.add", "product_id", "40", "quantity", "1");
        String key = json(get("api/sale/cart")).getString("products[0].cart_id");
        Assert.assertNotNull(key, "cart_id of the first line");
        Assert.assertNotNull(json(post("api/sale/cart.edit", "key", key, "quantity", "3")).get("success"), "edit success");
        Assert.assertNotNull(json(post("api/sale/cart.remove", "key", key)).get("success"), "remove success");
    }

    @Test(description = "API-38 System API set customer")
    public void api38() {
        apiLogin();
        Response r = post("api/sale/customer", "customer_id", "0", "customer_group_id", "1", "firstname", "Ahmed",
                "lastname", "Test", "email", uniqueEmail(), "telephone", "0123456789");
        assertOk(r);
        Assert.assertNotNull(json(r).get("success"), "success");
    }

    @Test(description = "API-39 System API set customer rejects an invalid email")
    public void api39() {
        apiLogin();
        Response r = post("api/sale/customer", "customer_id", "0", "customer_group_id", "1", "firstname", "Ahmed",
                "lastname", "Test", "email", "user@", "telephone", "0123456789");
        assertOk(r);
        Assert.assertNotNull(json(r).get("error.email"), "error.email");
    }

    @Test(description = "API-40 System API load of an unknown order causes no server error")
    public void api40() {
        apiLogin();
        Response r = get("api/sale/order.load", "order_id", "999999");
        Assert.assertTrue(r.getStatusCode() < 500, "status " + r.getStatusCode());
    }

    @Test(description = "API-41 System API order history update (needs -DorderId)")
    public void api41() {
        apiLogin();
        if (ORDER_ID.isEmpty()) {
            throw new SkipException("API-41 needs -DorderId of an existing order");
        }
        Response r = post("api/sale/order.addHistory", "order_id", ORDER_ID, "order_status_id", "2", "comment", "API test");
        assertOk(r);
        Assert.assertNotNull(json(r).get("success"), "success");
    }
}
