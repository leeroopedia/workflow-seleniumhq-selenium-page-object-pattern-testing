package com.example.tests;

import com.example.utils.DriverFactory;
import com.example.utils.TestConfig;
import java.util.logging.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;

/**
 * Base test class that manages the WebDriver lifecycle.
 *
 * <p>Each test method gets a fresh browser session via {@link DriverFactory}.
 * Configuration is read from {@link TestConfig} (system properties or
 * {@code config/test.properties}).
 */
public abstract class BaseTest {

    private static final Logger LOG = Logger.getLogger(BaseTest.class.getName());

    protected WebDriver driver;

    @BeforeEach
    void setUp() {
        driver = DriverFactory.createDriver(
                TestConfig.getBrowser(),
                TestConfig.isHeadless()
        );
        LOG.info(() -> "Browser session started: " + driver.getClass().getSimpleName());
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
            LOG.info("Browser session terminated");
        }
    }

    /**
     * Navigates the browser to the given path relative to the configured base URL.
     */
    protected void navigateTo(String path) {
        String url = TestConfig.getBaseUrl() + path;
        LOG.info(() -> "Navigating to " + url);
        driver.get(url);
    }
}
