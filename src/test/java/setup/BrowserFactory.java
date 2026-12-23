package setup;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.util.HashMap;
import java.util.Map;

public final class BrowserFactory {

    private BrowserFactory() {}

    public static WebDriver create(String browser, boolean headless) {
        String name = browser == null ? "chrome" : browser.trim().toLowerCase();
        switch (name) {
            case "firefox":
                return new FirefoxDriver(firefoxOptions(headless));
            case "chrome":
                return new ChromeDriver(chromeOptions(headless));
            default:
                throw new IllegalArgumentException("Unsupported browser: " + browser);
        }
    }

    // Suppresses the "password found in a data breach" dialog that otherwise
    // appears after logging in with SauceDemo's demo credentials.
    private static ChromeOptions chromeOptions(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080");
        }
        options.addArguments("--disable-features=PasswordLeakDetection");
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        options.setExperimentalOption("prefs", prefs);
        return options;
    }

    private static FirefoxOptions firefoxOptions(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments("-headless");
            options.addArguments("--width=1920");
            options.addArguments("--height=1080");
        }
        return options;
    }
}
