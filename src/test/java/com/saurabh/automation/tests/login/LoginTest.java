package com.saurabh.automation.tests.login;

import com.saurabh.automation.base.BaseTest;
import com.saurabh.automation.pages.DashboardPage;
import com.saurabh.automation.pages.LoginPage;
import org.testng.annotations.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class LoginTest extends BaseTest {

    private static final String USERNAME = "Admin";
    private static final String PASSWORD = "admin123";

    @Test
    public void shouldLoginWithValidCredentials() {
        DashboardPage dashboardPage = new LoginPage(page())
                .open()
                .loginAs(USERNAME, PASSWORD);

        assertThat(dashboardPage.heading()).isVisible();
    }

    @Test
    public void shouldShowErrorForInvalidPassword() {
        LoginPage loginPage = new LoginPage(page())
                .open()
                .enterUsername("Admin")
                .enterPassword("wrongPassword")
                .clickLogin();

        assertThat(loginPage.errorAlert()).hasText("Invalid credentials");
    }

    @Test
    public void shouldShowErrorForInvalidUsername() {
        LoginPage loginPage = new LoginPage(page())
                .open()
                .enterUsername("Admin123")
                .enterPassword("wrongPassword")
                .clickLogin();

        assertThat(loginPage.errorAlert()).hasText("Invalid credentials");
    }

    @Test
    public void shouldShowRequiredForBlankUsername() {
        LoginPage loginPage = new LoginPage(page())
                .open()
                .enterPassword("admin123")
                .clickLogin();

        assertThat(loginPage.usernameRequiredError()).hasText("Required");
    }

    @Test
    public void shouldShowRequiredForBlankPassword() {
        LoginPage loginPage = new LoginPage(page())
                .open()
                .enterUsername("Admin123")
                .clickLogin();

        assertThat(loginPage.passwordRequiredError()).hasText("Required");
    }

    @Test
    public void shouldShowRequiredMessagesForBlankUsernameAndPassword() {
        LoginPage loginPage = new LoginPage(page())
                .open()
                .clickLogin();

        assertThat(loginPage.usernameRequiredError()).hasText("Required");
        assertThat(loginPage.passwordRequiredError()).hasText("Required");
    }
}
