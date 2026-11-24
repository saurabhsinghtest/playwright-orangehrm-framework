package com.saurabh.automation.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.saurabh.automation.config.TestConfig;

/**
 * Page object for the OrangeHRM login page.
 *
 * <p>Receives its {@link Page} through the constructor only - it never
 * touches {@code PlaywrightManager} or any {@link ThreadLocal} state, and it
 * performs no assertions. This class owns the login URL path; {@link
 * TestConfig} supplies only the base URL.</p>
 *
 * <p>Elements that tests need to verify are exposed as {@link Locator}s so
 * tests can use Playwright's auto-retrying web-first assertions.</p>
 */
public final class LoginPage {

    private static final String LOGIN_PATH = "/web/index.php/auth/login";

    private final Page page;
    private final Locator usernameInput;
    private final Locator passwordInput;
    private final Locator loginButton;
    private final Locator errorAlert;
    private final Locator usernameRequiredError;
    private final Locator passwordRequiredError;

    public LoginPage(Page page) {
        this.page = page;
        this.usernameInput = page.getByPlaceholder("Username");
        this.passwordInput = page.getByPlaceholder("Password");
        this.loginButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login"));
        this.errorAlert = page.getByRole(AriaRole.ALERT);
        this.usernameRequiredError = page.locator(".oxd-form-row")
                .filter(new Locator.FilterOptions().setHas(usernameInput))
                .locator(".oxd-input-field-error-message");
        this.passwordRequiredError = page.locator(".oxd-form-row")
                .filter(new Locator.FilterOptions().setHas(passwordInput))
                .locator(".oxd-input-field-error-message");
    }

    /**
     * Navigates to the login page.
     *
     * @return this page, for chaining
     */
    public LoginPage open() {
        page.navigate(TestConfig.baseUrl() + LOGIN_PATH);
        return this;
    }

    /**
     * Waits until the browser is on the login page URL, e.g. after logout.
     *
     * @return this page, for chaining
     */
    public LoginPage waitUntilLoaded() {
        page.waitForURL("**/auth/login");
        return this;
    }

    /**
     * Submits the login form with the given credentials and waits for the
     * post-login navigation to the dashboard.
     *
     * @return the {@link DashboardPage} landed on after a successful login
     */
    public DashboardPage loginAs(String username, String password) {
        usernameInput.fill(username);
        passwordInput.fill(password);
        loginButton.click();
        page.waitForURL("**/dashboard/**");
        return new DashboardPage(page);
    }

    public LoginPage enterUsername(String username) {
        usernameInput.fill(username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        passwordInput.fill(password);
        return this;
    }

    /**
     * Clicks Login without waiting for any navigation, so it can be used for
     * negative scenarios that stay on the login page.
     *
     * @return this page, for chaining
     */
    public LoginPage clickLogin() {
        loginButton.click();
        return this;
    }

    /**
     * Opens the social-media link whose {@code href} contains the given text
     * (e.g. {@code "linkedin"}) and returns the new tab it opens.
     *
     * @param hrefContains a substring that uniquely identifies the link's href
     * @return the popup {@link Page} opened by the link
     */
    public Page openSocialLink(String hrefContains) {
        return page.waitForPopup(() -> page.locator("a[href*='" + hrefContains + "']").click());
    }

    /**
     * @return the Login button
     */
    public Locator loginButton() {
        return loginButton;
    }

    /**
     * @return the alert shown for invalid credentials
     */
    public Locator errorAlert() {
        return errorAlert;
    }

    /**
     * @return the "Required" validation message under the Username field
     */
    public Locator usernameRequiredError() {
        return usernameRequiredError;
    }

    /**
     * @return the "Required" validation message under the Password field
     */
    public Locator passwordRequiredError() {
        return passwordRequiredError;
    }
}
