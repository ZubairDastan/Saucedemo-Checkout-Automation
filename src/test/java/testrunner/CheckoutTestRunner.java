package testrunner;

import com.github.javafaker.Faker;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import page.Cart;
import page.Checkout;
import page.Products;
import setup.Setup;

@Epic("SauceDemo E2E")
@Feature("Checkout")
public class CheckoutTestRunner extends Setup {
    Products products;
    Cart cart;
    Checkout checkout;
    Faker faker;

    String firstName, lastName, postalCode;
    final String product1 = "Sauce Labs Backpack";
    final String product2 = "Sauce Labs Bike Light";

    // Allows this runner to be executed on its own; no-op inside the full suite.
    @BeforeClass
    public void prepare() {
        loginIfNeeded();
    }

    @Story("Products can be added to the cart")
    @Test(priority = 2, description = "User can add products to the cart")
    public void addProductsToCart() {
        products = new Products(driver);

        products.addProductToCart(product1);
        products.addProductToCart(product2);

        // Cart badge should reflect the two products added
        products.assertCartCount(2);
    }

    @Story("User can proceed to checkout")
    @Test(priority = 3, description = "User can proceed to checkout and the cart contents are correct")
    public void proceedToCheckout() {
        products = new Products(driver);
        cart = new Cart(driver);

        products.openCart();
        cart.assertItemInCart(product1);
        cart.assertItemInCart(product2);
        cart.clickCheckout();
    }

    @Story("User can complete the checkout and place the order")
    @Test(priority = 4, description = "User can complete the checkout and place the order")
    public void completeCheckout() {
        checkout = new Checkout(driver);
        faker = new Faker();
        firstName = faker.name().firstName();
        lastName = faker.name().lastName();
        postalCode = faker.address().zipCode();

        checkout.enterInformation(firstName, lastName, postalCode);
        checkout.assertOverviewTotals();
        checkout.finish();
        checkout.assertOrderComplete();
    }
}
