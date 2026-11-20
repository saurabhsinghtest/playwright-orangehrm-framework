package com.saurabh.automation.tests.login;


import com.saurabh.automation.base.BaseTest;
import com.saurabh.automation.pages.DashboardPage;
import com.saurabh.automation.pages.LoginPage;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class DashboardTest extends BaseTest {

    private static final String USERNAME = "Admin";
    private static final String PASSWORD = "admin123";

    @Test
    public void shouldLogoutAndReturnToLoginPage() {

        DashboardPage dashboardPage = new LoginPage(page())
                .open()
                .loginAs(USERNAME, PASSWORD);

        LoginPage loginPage = dashboardPage.logout();

        // verification will go here
    }
}