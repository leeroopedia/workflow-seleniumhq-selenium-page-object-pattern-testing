package com.example.utils;

import java.time.Duration;
import java.util.logging.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/**
 * Factory that creates {@link WebDriver} instances based on configuration.
 *
 * <p>The browser choice and headless flag can be controlled via system properties
 * ({@code -Dbrowser=chrome}, {@code -Dheadless=true}) or through the
 * {@code config/test.properties} file.
 */
public final class DriverFactory {

    private static final Logger LOG = Logger.getLogger(DriverFactory.class.getName());

    private DriverFactory() {
        // utility class
    }

    /**
     * Creates a new WebDriver for the requested browser.
     *
     * @param browser  browser name: "chrome", "firefox", or "edge"
     * @param headless whether to run in headless mode
     * @return a configured, ready-to-use WebDriver
     */
    public static WebDriver createDriver(String browser, boolean headless) {
        LOG.info(() -> String.format("Creating %s driver (headless=%s)", browser, headless));

        WebDriver driver = switch (browser.toLowerCase()) {
            case "firefox" -> createFirefoxDriver(headless);
            case "edge" -> createEdgeDriver(headless);
            default -> createChromeDriver(headless);
        };

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        driver.manage().window().maximize();

        return driver;
    }

    private static WebDriver createChromeDriver(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
        return new ChromeDriver(options);
    }

    private static WebDriver createFirefoxDriver(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments("--headless");
        }
        return new FirefoxDriver(options);
    }

    private static WebDriver createEdgeDriver(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
        return new EdgeDriver(options);
    }
}
