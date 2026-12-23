package page;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.testng.Assert;
import utils.Waits;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Checkout {
    WebDriver driver;

    // Step one: "Your Information"
    @FindBy(id = "first-name")
    WebElement firstName;

    @FindBy(id = "last-name")
    WebElement lastName;

    @FindBy(id = "postal-code")
    WebElement postalCode;

    @FindBy(css = "[data-test='error']")
    WebElement errorMessage;

    // Step two: "Overview"
    @FindBy(className = "summary_subtotal_label")
    WebElement itemTotalLabel;

    @FindBy(className = "summary_tax_label")
    WebElement taxLabel;

    @FindBy(className = "summary_total_label")
    WebElement totalLabel;

    // Step three: "Complete"
    @FindBy(className = "complete-header")
    WebElement completeHeader;

    public Checkout(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    public void enterInformation(String first, String last, String zip) {
        enterFirstName(first);
        lastName.sendKeys(last);
        postalCode.sendKeys(zip);
        clickContinue();
    }

    public void enterFirstName(String first) {
        Waits.visible(driver, By.id("first-name")).sendKeys(first);
    }

    public void enterLastName(String last) {
        Waits.visible(driver, By.id("last-name")).sendKeys(last);
    }

    public void enterPostalCode(String zip) {
        Waits.visible(driver, By.id("postal-code")).sendKeys(zip);
    }

    public void clickContinue() {
        Waits.clickable(driver, By.id("continue")).click();
    }

    public String getErrorMessage() {
        return Waits.visible(driver, By.cssSelector("[data-test='error']")).getText();
    }

    public void assertErrorContains(String expectedFragment) {
        String actual = getErrorMessage();
        Assert.assertTrue(actual.contains(expectedFragment),
                "Expected error to contain '" + expectedFragment + "' but was '" + actual + "'");
    }

    // Verifies the overview is reached and that item total + tax equals the total.
    // Money math uses BigDecimal so we never trip over floating-point drift.
    public void assertOverviewTotals() {
        Waits.visible(driver, By.className("summary_total_label"));
        BigDecimal itemTotal = parseAmount(itemTotalLabel.getText());
        BigDecimal tax = parseAmount(taxLabel.getText());
        BigDecimal total = parseAmount(totalLabel.getText());
        BigDecimal expected = itemTotal.add(tax).setScale(2, RoundingMode.HALF_UP);
        Assert.assertEquals(total, expected,
                "Total should equal item total plus tax (item=" + itemTotal
                        + ", tax=" + tax + ", total=" + total + ")");
    }

    public void finish() {
        Waits.clickable(driver, By.id("finish")).click();
    }

    public void assertOrderComplete() {
        Assert.assertEquals(
                Waits.visible(driver, By.className("complete-header")).getText(),
                "Thank you for your order!");
    }

    private BigDecimal parseAmount(String label) {
        return new BigDecimal(label.replaceAll("[^0-9.]", ""))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
