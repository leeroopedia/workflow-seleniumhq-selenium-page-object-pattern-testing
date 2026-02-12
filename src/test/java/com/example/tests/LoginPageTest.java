package com.example.tests;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.pages.LoginPage;
import java.util.logging.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.PageFactory;

/**
 * Tests for the login page using the Page Object pattern.
 *
 * <p>This test class demonstrates Step 5 of the workflow: writing tests
 * that interact with page objects rather than raw WebElements. Notice how
 * the test methods read like business requirements.
 *
 * <p><strong>Note:</strong> These tests target a sample HTML page
 * ({@code src/test/resources/login.html}). To run against a real application,
 * update the {@code baseUrl} in {@code config/test.properties}.
 */
@DisplayName("Login Page Tests")
class LoginPageTest extends BaseTest {

    private static final Logger LOG = Logger.getLogger(LoginPageTest.class.getName());

    private LoginPage loginPage;

    @BeforeEach
    void navigateToLogin() {
        // Load the sample login page bundled with the project
        String loginHtmlPath = getClass().getClassLoader()
                .getResource("login.html")
                .toExternalForm();
        driver.get(loginHtmlPath);
        loginPage = PageFactory.initElements(driver, LoginPage.class);
    }

    @Test
    @DisplayName("Login page should be displayed")
    void shouldDisplayLoginPage() {
        assertThat(loginPage.isLoaded())
                .as("Login page should be loaded")
                .isTrue();
    }

    @Test
    @DisplayName("Should show error for invalid credentials")
    void shouldShowErrorForInvalidCredentials() {
        loginPage.loginExpectingError("wrong-user", "wrong-pass");
        assertThat(loginPage.getErrorMessageText())
                .as("Error message should indicate invalid credentials")
                .contains("Invalid");
    }

    @Test
    @DisplayName("Should accept valid credentials")
    void shouldAcceptValidCredentials() {
        // The sample login.html redirects to dashboard.html on valid creds
        var dashboard = loginPage.loginAs("admin", "admin123");
        assertThat(dashboard.isLoaded())
                .as("Dashboard should be displayed after successful login")
                .isTrue();
    }

    @Test
    @DisplayName("Should allow entering username")
    void shouldAllowEnteringUsername() {
        loginPage.enterUsername("testuser");
        // Fluent API: enterUsername returns the page for chaining
        assertThat(loginPage.isLoaded()).isTrue();
    }
}
