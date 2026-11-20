package com.saurabh.automation.tests.pim;

import com.saurabh.automation.base.BaseTest;
import com.saurabh.automation.pages.EmployeeDetailsPage;
import com.saurabh.automation.pages.LoginPage;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class EmployeeTest extends BaseTest {
    private static final String USERNAME = "Admin";
    private static final String PASSWORD = "admin123";

    @Test
    public void shouldAddEmployeeSuccessfully() {

        String firstName = "John";
        String lastName = "Automation" + System.currentTimeMillis();

        EmployeeDetailsPage employeeDetailsPage = new LoginPage(page())
                .open()
                .loginAs(USERNAME, PASSWORD)
                .openPim()
                .clickAddEmployee()
                .enterFirstName(firstName)
                .enterLastName(lastName)
                .clickSave();

        assertThat(employeeDetailsPage.isDisplayed())
                .isTrue();
    }
}
