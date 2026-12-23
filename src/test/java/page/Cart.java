package page;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.testng.Assert;
import utils.Waits;

import java.util.List;

public class Cart {
    WebDriver driver;

    @FindBy(className = "inventory_item_name")
    List<WebElement> itemNames;

    public Cart(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    public void assertItemInCart(String productName) {
        // Wait for the cart list to render before reading item names.
        Waits.visible(driver, By.className("cart_item"));
        boolean found = itemNames.stream().anyMatch(e -> e.getText().equals(productName));
        Assert.assertTrue(found, "Cart should contain product: " + productName);
    }

    public void clickCheckout() {
        Waits.clickable(driver, By.id("checkout")).click();
    }
}
