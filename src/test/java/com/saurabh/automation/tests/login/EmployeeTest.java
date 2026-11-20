package com.saurabh.automation.tests.login;

import com.saurabh.automation.base.BaseTest;
import com.saurabh.automation.pages.AddEmployeePage;
import com.saurabh.automation.pages.EmployeeDetailsPage;
import com.saurabh.automation.pages.LoginPage;
import com.saurabh.automation.testdata.EmployeeData;
import com.saurabh.automation.testdata.TestDataFactory;
import org.testng.annotations.Test;

import java.util.concurrent.ThreadLocalRandom;

import static org.assertj.core.api.Assertions.assertThat;
public class EmployeeTest extends BaseTest {

    private static final String USERNAME = "Admin";
    private static final String PASSWORD = "admin123";

    @Test
    public void shouldAddEmployeeSuccessfully() {

        EmployeeData employee = TestDataFactory.randomEmployee();

        AddEmployeePage addEmployeePage = new LoginPage(page())
                .open()
                .loginAs(USERNAME, PASSWORD)
                .openPim()
                .clickAddEmployee()
                .enterFirstName(employee.firstName())
                .enterMiddleName(employee.middleName())
                .enterLastName(employee.lastName())
                .enterEmployeeId(employee.employeeId());

        EmployeeDetailsPage employeeDetailsPage =
                addEmployeePage.clickSave();

        assertThat(addEmployeePage
                .getUpdatedSuccessfullyText()
                .textContent())
                .contains("Successfully Saved");

        assertThat(employeeDetailsPage.isDisplayed())
                .isTrue();
    }
}
