package com.example.utils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.logging.Logger;

/**
 * Loads test configuration from {@code config/test.properties}, with
 * system property overrides.
 *
 * <p>Resolution order (highest priority first):
 * <ol>
 *   <li>System properties ({@code -Dbrowser=firefox})</li>
 *   <li>{@code config/test.properties}</li>
 *   <li>Hard-coded defaults</li>
 * </ol>
 */
public final class TestConfig {

    private static final Logger LOG = Logger.getLogger(TestConfig.class.getName());
    private static final Properties PROPS = new Properties();

    static {
        Path configPath = Path.of("config", "test.properties");
        if (Files.exists(configPath)) {
            try (InputStream in = Files.newInputStream(configPath)) {
                PROPS.load(in);
                LOG.info("Loaded configuration from " + configPath.toAbsolutePath());
            } catch (IOException e) {
                LOG.warning("Could not load config/test.properties: " + e.getMessage());
            }
        }
    }

    private TestConfig() {
        // utility class
    }

    /**
     * Returns the configured browser name (default: "chrome").
     */
    public static String getBrowser() {
        return resolve("browser", "chrome");
    }

    /**
     * Returns whether tests should run headless (default: true).
     */
    public static boolean isHeadless() {
        return Boolean.parseBoolean(resolve("headless", "true"));
    }

    /**
     * Returns the base URL for the application under test.
     */
    public static String getBaseUrl() {
        return resolve("baseUrl", "https://www.selenium.dev/selenium/web");
    }

    /**
     * Returns the implicit wait timeout in seconds (default: 10).
     */
    public static int getImplicitWaitSeconds() {
        return Integer.parseInt(resolve("implicitWaitSeconds", "10"));
    }

    /**
     * Returns the page-load timeout in seconds (default: 30).
     */
    public static int getPageLoadTimeoutSeconds() {
        return Integer.parseInt(resolve("pageLoadTimeoutSeconds", "30"));
    }

    private static String resolve(String key, String defaultValue) {
        String sysVal = System.getProperty(key);
        if (sysVal != null && !sysVal.isBlank()) {
            return sysVal;
        }
        return PROPS.getProperty(key, defaultValue);
    }
}
