package com.example.components;

import com.example.pages.BasePage;
import com.example.pages.DashboardPage;
import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.CacheLookup;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

/**
 * Page component representing a navigation bar shared across multiple pages.
 *
 * <p>Page components follow the same Page Object conventions (annotated fields,
 * PageFactory initialization) but model reusable UI fragments rather than
 * full pages. They can be embedded inside page objects or initialized
 * independently.
 */
public class NavigationBar extends BasePage {

    private static final Logger LOG = Logger.getLogger(NavigationBar.class.getName());

    @FindBy(css = "nav .brand-logo")
    @CacheLookup
    private WebElement brandLogo;

    @FindBy(css = "nav .nav-link")
    @CacheLookup
    private List<WebElement> navLinks;

    @FindBy(css = "nav .nav-link.active")
    private WebElement activeLink;

    public NavigationBar(WebDriver driver) {
        super(driver);
    }

    /**
     * Clicks the brand logo to navigate back to the dashboard.
     */
    public DashboardPage clickLogo() {
        LOG.fine("Clicking brand logo to return to dashboard");
        clickWhenVisible(brandLogo);
        return PageFactory.initElements(driver, DashboardPage.class);
    }

    /**
     * Returns the labels of all navigation links.
     */
    public List<String> getNavLinkTexts() {
        return navLinks.stream()
                .map(WebElement::getText)
                .map(String::trim)
                .collect(Collectors.toList());
    }

    /**
     * Returns the label of the currently active navigation link.
     */
    public String getActiveLinkText() {
        return getTextWhenVisible(activeLink);
    }

    /**
     * Clicks a navigation link by its visible text.
     *
     * @param linkText the text of the link to click
     */
    public void navigateTo(String linkText) {
        LOG.info(() -> "Navigating to: " + linkText);
        navLinks.stream()
                .filter(link -> link.getText().trim().equalsIgnoreCase(linkText))
                .findFirst()
                .ifPresent(this::clickWhenVisible);
    }
}
