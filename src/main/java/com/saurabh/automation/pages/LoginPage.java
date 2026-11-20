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
 */
public final class LoginPage {

    private static final String LOGIN_PATH = "/web/index.php/auth/login";

    private final Page page;
    private final Locator usernameInput;
    private final Locator passwordInput;
    private final Locator loginButton;
    private final Locator errorMessage;
    private final Locator requiredUsernameFieldErrorMessage;
    private final Locator requiredPasswordFieldErrorMessage;

    public LoginPage(Page page) {
        this.page = page;
        this.usernameInput = page.getByPlaceholder("Username");
        this.passwordInput = page.getByPlaceholder("Password");
        this.loginButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login"));
        this.errorMessage = page.getByRole(AriaRole.ALERT);
        this.requiredUsernameFieldErrorMessage = page.locator(
                "//input[@placeholder='Username']/ancestor::div[@class='oxd-form-row']"
                        + "//span[contains(@class,'oxd-input-field-error-message')]"
        );
        this.requiredPasswordFieldErrorMessage = page.locator(
                "//input[@placeholder='Password']/ancestor::div[@class='oxd-form-row']"
                        + "//span[contains(@class,'oxd-input-field-error-message')]"
        );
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
     * Submits the login form with the given credentials.
     *
     * @return the {@link DashboardPage} landed on after a successful login
     */
    public DashboardPage loginAs(String username, String password) {
        usernameInput.fill(username);
        passwordInput.fill(password);
        loginButton.click();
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

    public LoginPage clickLogin() {
        loginButton.click();
        return this;
    }

    public String getErrorMessage() {
        return errorMessage.textContent();
    }

    public String getRequiredUsernameFieldErrorMessage() {
        return requiredUsernameFieldErrorMessage.textContent();
    }

    public String getRequiredPasswordFieldErrorMessage() {
        return requiredPasswordFieldErrorMessage.textContent();
    }
}
