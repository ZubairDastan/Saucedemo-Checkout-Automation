package utils;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Properties;

public final class Utils {

    private Utils() {}

    private static final Properties properties = new Properties();

    static {
        try (FileInputStream fileInput = new FileInputStream("src/test/resources/config.properties")) {
            properties.load(fileInput);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties file", e);
        }
    }

    public static String getBaseUrl() {
        return resolve("SAUCE_BASE_URL", "baseURL", null);
    }

    public static String getUserName() {
        return resolve("SAUCE_USERNAME", "username", null);
    }

    public static String getPassword() {
        return resolve("SAUCE_PASSWORD", "password", null);
    }

    public static boolean getHeadless() {
        return Boolean.parseBoolean(resolve("SAUCE_HEADLESS", "headless", "false"));
    }

    public static String getBrowser() {
        return resolve("SAUCE_BROWSER", "browser", "chrome");
    }

    public static int getDefaultWaitSeconds() {
        return Integer.parseInt(resolve("SAUCE_WAIT_SECONDS", "waitTimeoutSeconds", "10"));
    }

    // Env var wins over config.properties so CI can override values without
    // editing committed files; falls back to the given default if neither is set.
    private static String resolve(String envKey, String propKey, String fallback) {
        String fromEnv = System.getenv(envKey);
        if (fromEnv != null && !fromEnv.isEmpty()) {
            return fromEnv;
        }
        return properties.getProperty(propKey, fallback);
    }

    // Attaches a screenshot to the Allure report (shown inline on failed tests)
    @io.qameta.allure.Attachment(value = "{name}", type = "image/png")
    public static byte[] attachScreenshot(WebDriver driver, String name) {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }

    // Filename includes time-to-the-millisecond so same-day re-runs don't overwrite.
    public static void takeScreenShot(WebDriver driver, String name) throws IOException {
        File screenshotFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        String stamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss-SSS").format(new Date());
        String fileWithPath = "./src/test/resources/screenshots/" + name + "_" + stamp + ".png";
        FileUtils.copyFile(screenshotFile, new File(fileWithPath));
    }

    public static void clearFolder(String folderPath) {
        File folder = new File(folderPath);
        if (folder.exists() && folder.isDirectory()) {
            File[] files = folder.listFiles();
            if (files == null) return;
            for (File file : files) {
                if (!file.isDirectory()) {
                    file.delete();
                }
            }
        }
    }
}
