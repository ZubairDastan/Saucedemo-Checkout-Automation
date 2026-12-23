package page;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.testng.Assert;
import utils.Utils;
import utils.Waits;

public class Login {
    public WebDriver driver;

    @FindBy(id = "user-name")
    WebElement userName;

    @FindBy(id = "password")
    WebElement password;

    @FindBy(id = "login-button")
    WebElement btnLogin;

    @FindBy(css = "[data-test='error']")
    WebElement errorMessage;

    public Login(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    public void standardLogin() {
        loginAs(Utils.getUserName(), Utils.getPassword());
    }

    public void loginAs(String user, String pass) {
        Waits.visible(driver, By.id("user-name"));
        userName.clear();
        if (user != null && !user.isEmpty()) {
            userName.sendKeys(user);
        }
        password.clear();
        if (pass != null && !pass.isEmpty()) {
            password.sendKeys(pass);
        }
        Waits.clickable(driver, By.id("login-button")).click();
    }

    public String getErrorMessage() {
        return Waits.visible(driver, By.cssSelector("[data-test='error']")).getText();
    }

    public void assertErrorContains(String expectedFragment) {
        String actual = getErrorMessage();
        Assert.assertTrue(actual.contains(expectedFragment),
                "Expected login error to contain '" + expectedFragment + "' but was '" + actual + "'");
    }
}
