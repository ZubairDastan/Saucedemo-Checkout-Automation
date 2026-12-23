package testrunner;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import page.Login;
import setup.Setup;
import utils.Utils;

/**
 * Negative login coverage across SauceDemo's test user matrix.
 *
 * The site exposes multiple fixture users — {@code locked_out_user} and
 * invalid credentials must both be rejected with distinct error messages.
 */
@Epic("SauceDemo E2E")
@Feature("Authentication")
public class LoginValidationTestRunner extends Setup {
    Login login;

    // Make each row independent — reload the login page so prior error
    // and field state do not leak across iterations.
    @BeforeMethod
    public void resetLoginForm() {
        driver.get(Utils.getBaseUrl());
        login = new Login(driver);
    }

    @DataProvider(name = "invalidLoginScenarios")
    public Object[][] invalidLoginScenarios() {
        return new Object[][]{
                {"",                "",              "Username is required"},
                {"standard_user",   "",              "Password is required"},
                {"locked_out_user", "secret_sauce",  "Sorry, this user has been locked out"},
                {"ghost_user",      "wrong_password", "Username and password do not match"},
        };
    }

    @Story("Login is blocked for invalid or locked-out credentials")
    @Test(priority = 5,
          dataProvider = "invalidLoginScenarios",
          description = "Login is blocked for invalid or locked-out credentials")
    public void loginIsBlocked(String user, String pass, String expectedError) {
        login.loginAs(user, pass);
        login.assertErrorContains(expectedError);
    }
}
