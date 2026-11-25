package com.saurabh.automation.tests.login;

import com.saurabh.automation.base.BaseTest;
import com.saurabh.automation.pages.DashboardPage;
import com.saurabh.automation.pages.LoginPage;
import io.qameta.allure.*;
import org.testng.annotations.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@Epic("OrangeHRM")
@Feature("Authentication")
@Story("Login")
public class LoginTest extends BaseTest {

    private static final String USERNAME = "Admin";
    private static final String PASSWORD = "admin123";

    @Test(description = "Login with valid credentials opens the Dashboard")
    @Severity(SeverityLevel.BLOCKER)
    public void shouldLoginWithValidCredentials() {
        DashboardPage dashboardPage = new LoginPage(page())
                .open()
                .loginAs(USERNAME, PASSWORD);

        assertThat(dashboardPage.heading()).isVisible();
    }

    @Test(description = "Invalid password shows 'Invalid credentials'")
    @Severity(SeverityLevel.CRITICAL)
    public void shouldShowErrorForInvalidPassword() {
        LoginPage loginPage = new LoginPage(page())
                .open()
                .enterUsername("Admin")
                .enterPassword("wrongPassword")
                .clickLogin();

        assertThat(loginPage.errorAlert()).hasText("Invalid credentials");
    }

    @Test(description = "Invalid username shows 'Invalid credentials'")
    @Severity(SeverityLevel.CRITICAL)
    public void shouldShowErrorForInvalidUsername() {
        LoginPage loginPage = new LoginPage(page())
                .open()
                .enterUsername("Admin123")
                .enterPassword("wrongPassword")
                .clickLogin();

        assertThat(loginPage.errorAlert()).hasText("Invalid credentials");
    }

    @Test(description = "Blank username shows 'Required'")
    @Severity(SeverityLevel.NORMAL)
    public void shouldShowRequiredForBlankUsername() {
        LoginPage loginPage = new LoginPage(page())
                .open()
                .enterPassword("admin123")
                .clickLogin();

        assertThat(loginPage.usernameRequiredError()).hasText("Required");
    }

    @Test(description = "Blank password shows 'Required'")
    @Severity(SeverityLevel.NORMAL)
    public void shouldShowRequiredForBlankPassword() {
        LoginPage loginPage = new LoginPage(page())
                .open()
                .enterUsername("Admin123")
                .clickLogin();

        assertThat(loginPage.passwordRequiredError()).hasText("Required");
    }

    @Test(description = "Blank username and password show 'Required'")
    @Severity(SeverityLevel.NORMAL)
    public void shouldShowRequiredMessagesForBlankUsernameAndPassword() {
        LoginPage loginPage = new LoginPage(page())
                .open()
                .clickLogin();

        assertThat(loginPage.usernameRequiredError()).hasText("Required");
        assertThat(loginPage.passwordRequiredError()).hasText("Required");
    }
}
