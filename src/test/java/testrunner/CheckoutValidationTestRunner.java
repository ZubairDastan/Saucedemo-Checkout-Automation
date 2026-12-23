package testrunner;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import page.Cart;
import page.Checkout;
import page.Products;
import setup.Setup;
import utils.Utils;

/**
 * Negative tests for the checkout "Your Information" form.
 *
 * Each row in the DataProvider fills two of the three required fields
 * and leaves exactly one empty, so the error is proven specific to the
 * omitted field rather than an artefact of cascade ordering.
 */
@Epic("SauceDemo E2E")
@Feature("Checkout Validation")
public class CheckoutValidationTestRunner extends Setup {
    Products products;
    Cart cart;
    Checkout checkout;

    @BeforeClass
    public void goToCheckoutInformation() {
        products = new Products(driver);
        cart = new Cart(driver);
        checkout = new Checkout(driver);

        loginIfNeeded();
        driver.get(Utils.getBaseUrl() + "inventory.html");
        products.addProductToCart("Sauce Labs Backpack");
        products.openCart();
        cart.clickCheckout();
    }

    // Each row is independent: refresh wipes any field state or prior error
    // so the DataProvider rows do not depend on execution order.
    @BeforeMethod
    public void resetCheckoutForm() {
        if (driver.getCurrentUrl().contains("checkout-step-one")) {
            driver.navigate().refresh();
        }
    }

    @DataProvider(name = "missingFieldScenarios")
    public Object[][] missingFieldScenarios() {
        return new Object[][]{
                {"",     "Doe", "1200", "First Name is required"},
                {"John", "",    "1200", "Last Name is required"},
                {"John", "Doe", "",     "Postal Code is required"},
        };
    }

    @Test(priority = 6,
          dataProvider = "missingFieldScenarios",
          description = "Checkout is blocked when a required field is missing")
    public void checkoutIsBlockedWhenFieldIsEmpty(String first, String last, String zip,
                                                  String expectedError) {
        if (!first.isEmpty()) checkout.enterFirstName(first);
        if (!last.isEmpty())  checkout.enterLastName(last);
        if (!zip.isEmpty())   checkout.enterPostalCode(zip);
        checkout.clickContinue();
        checkout.assertErrorContains(expectedError);
    }
}
