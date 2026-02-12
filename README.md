# Selenium Page Object Pattern Testing

> A complete, runnable reference for structuring browser tests with Selenium's Page Object pattern and PageFactory.

## Overview

### What is this?

This project demonstrates how to build maintainable browser automation tests using Selenium's built-in Page Object support. Instead of scattering CSS selectors and XPath expressions throughout your tests, you define page objects — classes that represent each page of your application — and let Selenium's PageFactory wire everything together automatically.

### Why use this?

Without the Page Object pattern, test code tends to mix page structure details (locators, HTML IDs, CSS classes) with business-level test logic (verifying a login works, checking search results). When the UI changes, you end up updating locators in dozens of test files. The Page Object pattern solves this by isolating locator definitions in one place per page, so a UI change only requires updating a single class.

### When to use this?

Use this approach when:
- Your test suite covers more than a handful of pages
- Multiple tests interact with the same page elements
- Page structure is expected to evolve over time
- You want tests that read like business requirements, not DOM manipulation scripts

**Example use cases:**
- E-commerce checkout flow testing across login, catalog, cart, and payment pages
- SaaS application regression suites that verify user workflows
- Form-heavy applications where locator maintenance is a real cost

---

## Quick Start

### Prerequisites

- Java 17+
- Maven 3.8+
- Chrome, Firefox, or Edge browser installed

### Installation

```bash
git clone https://github.com/leeroopedia/workflow-seleniumhq-selenium-page-object-pattern-testing.git
cd workflow-seleniumhq-selenium-page-object-pattern-testing
mvn compile
```

### Basic Usage

```bash
# Run all tests (headless Chrome by default)
mvn test

# Run with Firefox
mvn test -Dbrowser=firefox

# Run with visible browser (non-headless)
mvn test -Dheadless=false

# Run a specific test class
mvn test -Dtest=LoginPageTest
```

---

## Project Structure

```
workflow-seleniumhq-selenium-page-object-pattern-testing/
├── README.md
├── pom.xml                                      # Maven build + dependencies
├── config/
│   └── test.properties                          # Test configuration (browser, URLs, timeouts)
├── src/
│   ├── main/java/com/example/
│   │   ├── pages/                               # Page Object classes
│   │   │   ├── BasePage.java                    # Shared page utilities (waits, helpers)
│   │   │   ├── LoginPage.java                   # Login page with @FindBy + @CacheLookup
│   │   │   ├── DashboardPage.java               # Dashboard with @FindAll, @FindBys, List<WebElement>
│   │   │   └── SearchResultsPage.java           # Search results with list-based locators
│   │   ├── components/                          # Reusable UI components
│   │   │   └── NavigationBar.java               # Shared nav bar component
│   │   └── utils/                               # Support utilities
│   │       ├── DriverFactory.java               # WebDriver creation (Chrome/Firefox/Edge)
│   │       └── TestConfig.java                  # Configuration loader
│   └── test/
│       ├── java/com/example/tests/              # Test classes
│       │   ├── BaseTest.java                    # WebDriver lifecycle (setup/teardown)
│       │   ├── LoginPageTest.java               # Login tests using LoginPage object
│       │   └── DashboardPageTest.java           # Dashboard tests using advanced annotations
│       └── resources/                           # Sample HTML test fixtures
│           ├── login.html                       # Sample login page
│           └── dashboard.html                   # Sample dashboard page
└── .gitignore
```

**Why this structure?** The project follows standard Maven conventions so any Java developer will immediately know where to find things. Page objects live under `src/main` because they are reusable library code, while tests live under `src/test`. The `components/` directory separates shared UI fragments (navigation bars, footers) from full-page objects — a distinction that becomes important as the test suite grows.

---

## Configuration

All test settings are managed in `config/test.properties` and can be overridden via system properties on the command line.

### Key Parameters

| Parameter | Description | Default |
|-----------|-------------|---------|
| `browser` | Browser to run tests against (`chrome`, `firefox`, `edge`) | `chrome` |
| `headless` | Run without visible browser window | `true` |
| `baseUrl` | Base URL of the application under test | `https://www.selenium.dev/selenium/web` |
| `implicitWaitSeconds` | Implicit wait timeout for element lookups | `10` |
| `pageLoadTimeoutSeconds` | Maximum time to wait for page loads | `30` |

Override any parameter on the command line:
```bash
mvn test -Dbrowser=firefox -Dheadless=false -DbaseUrl=http://localhost:8080
```

---

## Detailed Usage

### Step-by-Step Guide

The workflow follows five steps that map directly to the code in this project:

#### Step 1: Define Page Object Classes

Create a class per page with `@FindBy`-annotated `WebElement` fields. Each field declares *what* to find, not *how* to use it.

```java
public class LoginPage extends BasePage {

    @FindBy(id = "username")
    @CacheLookup                       // cache — element never changes
    private WebElement usernameField;

    @FindBy(css = "button[type='submit']")
    private WebElement loginButton;

    @FindBy(css = ".error-message")
    private WebElement errorMessage;   // no cache — appears dynamically
}
```

See: [`LoginPage.java`](src/main/java/com/example/pages/LoginPage.java)

#### Step 2: Initialize with PageFactory

`PageFactory.initElements()` scans the class for annotated fields and replaces each one with a lazy-loading proxy. Elements are not looked up until you actually call a method on them.

```java
LoginPage loginPage = PageFactory.initElements(driver, LoginPage.class);
```

#### Step 3: Configure Element Caching

Add `@CacheLookup` to elements that are always present on the page (headers, static buttons). Omit it for elements that appear dynamically or may be re-rendered by JavaScript frameworks.

```java
@FindBy(id = "header")
@CacheLookup               // looked up once, then reused
private WebElement header;

@FindBy(css = ".toast")
private WebElement toast;   // re-looked up every time (dynamic)
```

#### Step 4: Implement Interaction Methods

Page objects expose business-meaningful methods. They return the *next* page object so tests can chain navigation fluently.

```java
public DashboardPage loginAs(String username, String password) {
    clearAndType(usernameField, username);
    clearAndType(passwordField, password);
    clickWhenVisible(loginButton);
    return PageFactory.initElements(driver, DashboardPage.class);
}
```

See: [`LoginPage.java`](src/main/java/com/example/pages/LoginPage.java), [`DashboardPage.java`](src/main/java/com/example/pages/DashboardPage.java)

#### Step 5: Write Tests Using Page Objects

Tests read like specifications. They create page objects and call interaction methods — no raw `findElement()` calls, no locator strings.

```java
@Test
void shouldShowErrorForInvalidCredentials() {
    loginPage.loginExpectingError("wrong-user", "wrong-pass");
    assertThat(loginPage.getErrorMessageText()).contains("Invalid");
}
```

See: [`LoginPageTest.java`](src/test/java/com/example/tests/LoginPageTest.java), [`DashboardPageTest.java`](src/test/java/com/example/tests/DashboardPageTest.java)

### Advanced Annotations

| Annotation | Logic | Example |
|------------|-------|---------|
| `@FindBy` | Single locator | `@FindBy(id = "submit")` |
| `@FindAll` | OR — matches elements from **any** locator | `@FindAll({@FindBy(css = ".unread"), @FindBy(css = ".alert")})` |
| `@FindBys` | AND — chains locators (parent then child) | `@FindBys({@FindBy(id = "list"), @FindBy(css = ".item")})` |
| `@CacheLookup` | Caches element after first lookup | `@CacheLookup @FindBy(id = "header")` |

All annotation patterns are demonstrated in [`DashboardPage.java`](src/main/java/com/example/pages/DashboardPage.java).

---

## Development

### Running Tests

```bash
# All tests
mvn test

# Single test class
mvn test -Dtest=LoginPageTest

# Single test method
mvn test -Dtest=LoginPageTest#shouldDisplayLoginPage
```

### Adding a New Page Object

1. Create a class in `src/main/java/com/example/pages/` extending `BasePage`
2. Add `@FindBy`-annotated `WebElement` fields for each interactive element
3. Write interaction methods that return the appropriate next-page object
4. Create a test class in `src/test/java/com/example/tests/`

### Code Style

- Page objects should not contain assertions
- Interaction methods should return page objects for fluent chaining
- Use `@CacheLookup` only for elements that never re-render
- Keep locators as simple as possible (prefer `id` over `xpath`)

---

## References

- [Selenium Page Object Models documentation](https://www.selenium.dev/documentation/test_practices/encouraged/page_object_models/)
- [Selenium PageFactory source (Java)](https://github.com/SeleniumHQ/selenium/blob/trunk/java/src/org/openqa/selenium/support/PageFactory.java)
- [SeleniumHQ/selenium repository](https://github.com/SeleniumHQ/selenium)

---

## License

This project is provided under the [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0).
