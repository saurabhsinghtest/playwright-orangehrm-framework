package com.saurabh.automation.tests.login;

import com.saurabh.automation.base.BaseTest;
import com.saurabh.automation.config.TestConfig;
import com.saurabh.automation.pages.LoginPage;
import io.qameta.allure.*;
import org.testng.annotations.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@Epic("OrangeHRM")
@Feature("Authentication")
@Story("Logout")
public class DashboardTest extends BaseTest {


    @Test(groups = "smoke", description = "Logout returns the user to the Login page")
    @Severity(SeverityLevel.CRITICAL)
    public void shouldLogoutAndReturnToLoginPage() {
        LoginPage loginPage = new LoginPage(page())
                .open()
                .loginAs(TestConfig.username(), TestConfig.password())
                .logout()
                .waitUntilLoaded();

        assertThat(loginPage.loginButton()).isVisible();
    }
}
