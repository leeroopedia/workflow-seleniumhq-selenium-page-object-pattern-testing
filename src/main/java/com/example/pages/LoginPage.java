package com.example.pages;

import java.util.logging.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.CacheLookup;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

/**
 * Page object representing a login page.
 *
 * <p>Demonstrates the core Page Object pattern concepts:
 * <ul>
 *   <li>{@code @FindBy} — declarative element location</li>
 *   <li>{@code @CacheLookup} — caching stable elements</li>
 *   <li>Interaction methods that return the next page object for fluent chaining</li>
 * </ul>
 *
 * <h3>Usage</h3>
 * <pre>{@code
 * LoginPage loginPage = PageFactory.initElements(driver, LoginPage.class);
 * DashboardPage dashboard = loginPage.loginAs("user", "pass");
 * }</pre>
 */
public class LoginPage extends BasePage {

    private static final Logger LOG = Logger.getLogger(LoginPage.class.getName());

    // --- Element locators (Step 1: Define Page Object Classes) ---

    @FindBy(id = "username")
    @CacheLookup                       // safe to cache — always present on the page
    private WebElement usernameField;

    @FindBy(id = "password")
    @CacheLookup
    private WebElement passwordField;

    @FindBy(css = "button[type='submit']")
    @CacheLookup
    private WebElement loginButton;

    @FindBy(css = ".error-message")
    private WebElement errorMessage;   // not cached — only appears after failed login

    @FindBy(id = "remember-me")
    @CacheLookup
    private WebElement rememberMeCheckbox;

    // --- Constructor ---

    public LoginPage(WebDriver driver) {
        super(driver);
        // PageFactory will call this constructor via reflection
    }

    // --- Interaction methods (Step 4: Implement Interaction Methods) ---

    /**
     * Fills in credentials and clicks the login button.
     *
     * @return a {@link DashboardPage} representing the page shown after successful login
     */
    public DashboardPage loginAs(String username, String password) {
        LOG.info(() -> "Logging in as " + username);
        enterUsername(username);
        enterPassword(password);
        clickLogin();
        return PageFactory.initElements(driver, DashboardPage.class);
    }

    /**
     * Attempts a login that is expected to fail, remaining on the login page.
     *
     * @return this {@link LoginPage} for further assertions
     */
    public LoginPage loginExpectingError(String username, String password) {
        LOG.info(() -> "Attempting login expected to fail for " + username);
        enterUsername(username);
        enterPassword(password);
        clickLogin();
        return this;
    }

    public LoginPage enterUsername(String username) {
        clearAndType(usernameField, username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        clearAndType(passwordField, password);
        return this;
    }

    public LoginPage clickLogin() {
        clickWhenVisible(loginButton);
        return this;
    }

    public LoginPage toggleRememberMe() {
        clickWhenVisible(rememberMeCheckbox);
        return this;
    }

    /**
     * Returns the error message text displayed after a failed login attempt.
     */
    public String getErrorMessageText() {
        return getTextWhenVisible(errorMessage);
    }

    /**
     * Checks whether the login button is displayed, indicating we are on the login page.
     */
    public boolean isLoaded() {
        try {
            return loginButton.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
