package com.example.pages;

import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.CacheLookup;
import org.openqa.selenium.support.FindBy;

/**
 * Page object representing a search results page.
 *
 * <p>Demonstrates list-based element locators and methods that extract
 * structured data for assertions in tests.
 */
public class SearchResultsPage extends BasePage {

    private static final Logger LOG = Logger.getLogger(SearchResultsPage.class.getName());

    @FindBy(css = ".search-result")
    private List<WebElement> resultItems;

    @FindBy(css = ".result-count")
    @CacheLookup
    private WebElement resultCount;

    @FindBy(css = ".no-results-message")
    private WebElement noResultsMessage;

    @FindBy(css = ".search-result .result-title")
    private List<WebElement> resultTitles;

    public SearchResultsPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Returns the number of search result items displayed.
     */
    public int getResultCount() {
        return resultItems.size();
    }

    /**
     * Returns the displayed result count text (e.g. "42 results found").
     */
    public String getResultCountText() {
        return getTextWhenVisible(resultCount);
    }

    /**
     * Returns titles of all search results.
     */
    public List<String> getResultTitles() {
        return resultTitles.stream()
                .map(WebElement::getText)
                .map(String::trim)
                .collect(Collectors.toList());
    }

    /**
     * Returns the "no results" message when the search matched nothing.
     */
    public String getNoResultsMessageText() {
        return getTextWhenVisible(noResultsMessage);
    }

    /**
     * Checks whether any results are displayed.
     */
    public boolean hasResults() {
        return !resultItems.isEmpty();
    }
}
