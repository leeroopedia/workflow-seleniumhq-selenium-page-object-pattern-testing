package com.example.pages;

import java.time.Duration;
import java.util.logging.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Base class for all page objects, providing shared utilities such as
 * explicit waits and common interaction helpers.
 *
 * <p>Every page object should extend this class and call
 * {@code super(driver)} in its constructor so that the driver reference
 * and wait helper are available throughout the page object hierarchy.
 */
public abstract class BasePage {

    private static final Logger LOG = Logger.getLogger(BasePage.class.getName());

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        LOG.fine(() -> "Initialized page object: " + getClass().getSimpleName());
    }

    /**
     * Returns the page title as reported by the browser.
     */
    public String getTitle() {
        return driver.getTitle();
    }

    /**
     * Returns the current URL from the browser address bar.
     */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /**
     * Waits until the given element is visible, then clicks it.
     */
    protected void clickWhenVisible(WebElement element) {
        wait.until(ExpectedConditions.visibilityOf(element));
        element.click();
    }

    /**
     * Clears a text field and types the supplied value.
     */
    protected void clearAndType(WebElement element, String text) {
        wait.until(ExpectedConditions.visibilityOf(element));
        element.clear();
        element.sendKeys(text);
    }

    /**
     * Waits for an element to be visible, then returns its trimmed text content.
     */
    protected String getTextWhenVisible(WebElement element) {
        wait.until(ExpectedConditions.visibilityOf(element));
        return element.getText().trim();
    }
}
