package testrunner;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.Test;
import page.Login;
import page.Products;
import setup.Setup;

@Epic("SauceDemo E2E")
@Feature("Authentication")
public class LoginTestRunner extends Setup {
    Login login;
    Products products;

    @Story("User can log in with valid credentials")
    @Test(priority = 1, description = "User can login with valid credential")
    public void doLogin() {
        login = new Login(driver);
        products = new Products(driver);
        login.standardLogin();
        products.assertOnProductsPage();
    }
}
