package com.example.pages;

import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.CacheLookup;
import org.openqa.selenium.support.FindAll;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.FindBys;
import org.openqa.selenium.support.PageFactory;

/**
 * Page object representing the main dashboard shown after login.
 *
 * <p>Demonstrates advanced annotation patterns:
 * <ul>
 *   <li>{@code @FindBy} with List&lt;WebElement&gt; — locating multiple elements</li>
 *   <li>{@code @FindAll} — OR-combined locators (elements matching <em>any</em> strategy)</li>
 *   <li>{@code @FindBys} — AND-chained locators (parent → child narrowing)</li>
 * </ul>
 */
public class DashboardPage extends BasePage {

    private static final Logger LOG = Logger.getLogger(DashboardPage.class.getName());

    // --- Single element locators ---

    @FindBy(id = "welcome-message")
    @CacheLookup
    private WebElement welcomeMessage;

    @FindBy(css = "nav .user-menu")
    @CacheLookup
    private WebElement userMenu;

    @FindBy(id = "logout-link")
    private WebElement logoutLink;

    @FindBy(id = "search-input")
    @CacheLookup
    private WebElement searchInput;

    @FindBy(id = "search-button")
    @CacheLookup
    private WebElement searchButton;

    // --- List of elements ---

    @FindBy(css = ".dashboard-widget")
    private List<WebElement> widgets;

    // --- @FindAll: OR logic — matches elements found by either locator ---

    @FindAll({
        @FindBy(css = ".notification.unread"),
        @FindBy(css = ".alert.active")
    })
    private List<WebElement> activeNotifications;

    // --- @FindBys: AND (chained) logic — narrows within parent context ---

    @FindBys({
        @FindBy(id = "recent-activity"),
        @FindBy(css = ".activity-item")
    })
    private List<WebElement> recentActivityItems;

    // --- Constructor ---

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    // --- Interaction methods ---

    /**
     * Returns the welcome message displayed on the dashboard.
     */
    public String getWelcomeMessageText() {
        return getTextWhenVisible(welcomeMessage);
    }

    /**
     * Returns the number of widgets visible on the dashboard.
     */
    public int getWidgetCount() {
        return widgets.size();
    }

    /**
     * Returns the text content of all dashboard widgets.
     */
    public List<String> getWidgetTexts() {
        return widgets.stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());
    }

    /**
     * Returns the count of active (unread) notifications and alerts.
     */
    public int getActiveNotificationCount() {
        return activeNotifications.size();
    }

    /**
     * Returns the text of each recent activity item.
     */
    public List<String> getRecentActivityTexts() {
        return recentActivityItems.stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());
    }

    /**
     * Enters a search query and submits.
     */
    public SearchResultsPage searchFor(String query) {
        LOG.info(() -> "Searching for: " + query);
        clearAndType(searchInput, query);
        clickWhenVisible(searchButton);
        return PageFactory.initElements(driver, SearchResultsPage.class);
    }

    /**
     * Logs out and returns to the login page.
     */
    public LoginPage logout() {
        LOG.info("Logging out");
        clickWhenVisible(userMenu);
        clickWhenVisible(logoutLink);
        return PageFactory.initElements(driver, LoginPage.class);
    }

    /**
     * Checks whether the dashboard is loaded by verifying the welcome message is present.
     */
    public boolean isLoaded() {
        try {
            return welcomeMessage.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
