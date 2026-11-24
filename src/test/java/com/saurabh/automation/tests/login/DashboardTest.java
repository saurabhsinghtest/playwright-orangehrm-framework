package com.saurabh.automation.tests.login;

import com.saurabh.automation.base.BaseTest;
import com.saurabh.automation.pages.LoginPage;
import org.testng.annotations.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class DashboardTest extends BaseTest {

    private static final String USERNAME = "Admin";
    private static final String PASSWORD = "admin123";

    @Test
    public void shouldLogoutAndReturnToLoginPage() {
        LoginPage loginPage = new LoginPage(page())
                .open()
                .loginAs(USERNAME, PASSWORD)
                .logout()
                .waitUntilLoaded();

        assertThat(loginPage.loginButton()).isVisible();
    }
}
