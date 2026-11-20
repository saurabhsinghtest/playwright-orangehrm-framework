package com.saurabh.automation.tests.login;

import com.saurabh.automation.base.BaseTest;
import com.saurabh.automation.pages.DashboardPage;
import com.saurabh.automation.pages.LoginPage;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class LoginTest extends BaseTest {

    private static final String USERNAME = "Admin";
    private static final String PASSWORD = "admin123";

    @Test
    public void shouldLoginWithValidCredentials() {
        DashboardPage dashboardPage = new LoginPage(page())
                .open()
                .loginAs(USERNAME, PASSWORD);

        assertThat(dashboardPage.isDisplayed()).isTrue();
    }

    @Test
    public void shouldShowErrorForInvalidPassword(){
        LoginPage loginPage = new LoginPage(page())
                .open()
                .enterUsername("Admin")
                .enterPassword("wrongPassword")
                .clickLogin();

        assertThat(loginPage.getErrorMessage())
                .isEqualTo("Invalid credentials");
    }

    @Test
    public void shouldShowErrorForInvalidUsername(){
        LoginPage loginPage = new LoginPage(page())
                .open()
                .enterUsername("Admin123")
                .enterPassword("wrongPassword")
                .clickLogin();

        assertThat(loginPage.getErrorMessage())
                .isEqualTo("Invalid credentials");
    }

    @Test void shouldShowRequiredForBlankUsername(){
        LoginPage loginPage = new LoginPage(page())
                .open()
                .enterPassword("admin123")
                .clickLogin();
        assertThat(loginPage.getRequiredUsernameFieldErrorMessage())
                .isEqualTo("Required");

    }

    @Test void shouldShowRequiredForBlankPassword(){
        LoginPage loginPage = new LoginPage(page())
                .open()
                .enterUsername("Admin123")
                .clickLogin();
        assertThat(loginPage.getRequiredPasswordFieldErrorMessage())
                .isEqualTo("Required");

    }

    @Test void shouldShowRequiredMessagesForBlankUsernameAndPassword(){
        LoginPage loginPage = new LoginPage(page())
                .open()
                .clickLogin();
        assertThat(loginPage.getRequiredUsernameFieldErrorMessage())
                .isEqualTo("Required");
        assertThat(loginPage.getRequiredPasswordFieldErrorMessage())
                .isEqualTo("Required");

    }
}
