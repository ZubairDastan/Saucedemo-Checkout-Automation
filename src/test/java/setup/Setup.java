package setup;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeSuite;
import page.Login;
import utils.Utils;
import utils.Waits;

/**
 * Per-class driver lifecycle. The {@code driver} field is a non-static
 * instance field, so when TestNG runs classes in parallel each class
 * instance owns its own driver on its own thread — no shared state,
 * no ThreadLocal plumbing required at the test-runner level.
 */
public class Setup {
    protected WebDriver driver;

    @BeforeSuite(alwaysRun = true)
    public void cleanScreenshotsFolder() {
        Utils.clearFolder("src/test/resources/screenshots/");
    }

    @BeforeClass(alwaysRun = true)
    public void startBrowser() {
        driver = BrowserFactory.create(Utils.getBrowser(), Utils.getHeadless());
        driver.manage().window().setSize(new Dimension(1920, 1080));
        // Implicit waits stay OFF suite-wide. Every page interaction waits on an
        // explicit condition via utils.Waits — mixing the two mechanisms causes
        // unpredictable compound timeouts (documented Selenium anti-pattern).
        driver.get(Utils.getBaseUrl());
    }

    @AfterClass(alwaysRun = true)
    public void stopBrowser() {
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception ignored) {
                // Driver already dead; nothing useful we can do.
            } finally {
                driver = null;
            }
        }
    }

    @AfterMethod(alwaysRun = true)
    public void screenShot(ITestResult result) {
        if (ITestResult.FAILURE != result.getStatus() || driver == null) {
            return;
        }
        try {
            Utils.takeScreenShot(driver, result.getName());
            Utils.attachScreenshot(driver, result.getName());
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    // Logs in only if the login form is currently showing. Keeps each test
    // runner runnable in isolation (right-click > Run single class) while
    // staying a no-op inside a flow that already logged in. The 2-second
    // probe is intentional — we're asking "is the form here right now?",
    // not "wait for it to appear".
    protected void loginIfNeeded() {
        if (Waits.isPresent(driver, By.id("login-button"), 2)) {
            new Login(driver).standardLogin();
        }
    }
}
