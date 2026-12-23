package utils;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * The project's single waiting API.
 *
 * Implicit waits are OFF (see Setup) because mixing them with explicit waits
 * is a documented Selenium anti-pattern — the two mechanisms compound in ways
 * that produce unpredictable total timeouts. Every interaction in the suite
 * waits on an explicit condition through this class, with the default timeout
 * read from config (property {@code waitTimeoutSeconds}, env {@code SAUCE_WAIT_SECONDS}).
 */
public final class Waits {

    private Waits() {}

    public static WebElement visible(WebDriver driver, By locator) {
        return visible(driver, locator, Utils.getDefaultWaitSeconds());
    }

    public static WebElement visible(WebDriver driver, By locator, int seconds) {
        return wait(driver, seconds).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement clickable(WebDriver driver, By locator) {
        return clickable(driver, locator, Utils.getDefaultWaitSeconds());
    }

    public static WebElement clickable(WebDriver driver, By locator, int seconds) {
        return wait(driver, seconds).until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static boolean isPresent(WebDriver driver, By locator, int seconds) {
        try {
            wait(driver, seconds).until(ExpectedConditions.presenceOfElementLocated(locator));
            return true;
        } catch (TimeoutException ignored) {
            return false;
        }
    }

    private static WebDriverWait wait(WebDriver driver, int seconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(seconds));
    }
}
