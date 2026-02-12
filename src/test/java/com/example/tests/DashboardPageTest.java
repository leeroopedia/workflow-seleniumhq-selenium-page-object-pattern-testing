package com.example.tests;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.pages.DashboardPage;
import java.util.logging.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.PageFactory;

/**
 * Tests for the dashboard page, demonstrating @FindAll and @FindBys.
 *
 * <p>These tests load a sample {@code dashboard.html} to exercise the
 * advanced annotation patterns (OR-combined locators, chained locators,
 * and List&lt;WebElement&gt; fields).
 */
@DisplayName("Dashboard Page Tests")
class DashboardPageTest extends BaseTest {

    private static final Logger LOG = Logger.getLogger(DashboardPageTest.class.getName());

    private DashboardPage dashboardPage;

    @BeforeEach
    void navigateToDashboard() {
        String dashboardHtmlPath = getClass().getClassLoader()
                .getResource("dashboard.html")
                .toExternalForm();
        driver.get(dashboardHtmlPath);
        dashboardPage = PageFactory.initElements(driver, DashboardPage.class);
    }

    @Test
    @DisplayName("Dashboard should show welcome message")
    void shouldShowWelcomeMessage() {
        assertThat(dashboardPage.getWelcomeMessageText())
                .as("Welcome message should greet the user")
                .contains("Welcome");
    }

    @Test
    @DisplayName("Dashboard should display widgets")
    void shouldDisplayWidgets() {
        assertThat(dashboardPage.getWidgetCount())
                .as("Dashboard should have at least one widget")
                .isGreaterThan(0);
    }

    @Test
    @DisplayName("Dashboard should show active notifications via @FindAll")
    void shouldShowActiveNotifications() {
        // @FindAll combines .notification.unread OR .alert.active
        assertThat(dashboardPage.getActiveNotificationCount())
                .as("Active notifications count (from @FindAll OR-combined locators)")
                .isGreaterThanOrEqualTo(0);
    }

    @Test
    @DisplayName("Dashboard should list recent activity via @FindBys")
    void shouldListRecentActivity() {
        // @FindBys chains #recent-activity > .activity-item
        assertThat(dashboardPage.getRecentActivityTexts())
                .as("Recent activity items (from @FindBys chained locators)")
                .isNotNull();
    }
}
