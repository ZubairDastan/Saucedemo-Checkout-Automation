package page;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.testng.Assert;
import utils.Waits;

import java.util.List;

public class Products {
    WebDriver driver;

    @FindBy(className = "title")
    WebElement pageTitle;

    @FindBy(className = "shopping_cart_badge")
    List<WebElement> cartBadge; // list so an empty cart (no badge) does not throw

    public Products(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    public void assertOnProductsPage() {
        Assert.assertEquals(Waits.visible(driver, By.className("title")).getText(), "Products");
    }

    // Adds a product to the cart by its visible name, e.g. "Sauce Labs Backpack".
    // SauceDemo builds its button data-test attribute from the product name.
    public void addProductToCart(String productName) {
        String id = "add-to-cart-" + productName.toLowerCase()
                .replace("(", "")
                .replace(")", "")
                .replace(".", "")
                .replaceAll("\\s+", "-");
        Waits.clickable(driver, By.cssSelector("button[data-test='" + id + "']")).click();
    }

    public int getCartCount() {
        return cartBadge.isEmpty() ? 0 : Integer.parseInt(cartBadge.get(0).getText().trim());
    }

    public void assertCartCount(int expected) {
        if (expected > 0) {
            // Wait for the badge to appear so the count read cannot race the UI update.
            Waits.visible(driver, By.className("shopping_cart_badge"));
        }
        Assert.assertEquals(getCartCount(), expected);
    }

    public void openCart() {
        Waits.clickable(driver, By.className("shopping_cart_link")).click();
    }
}
