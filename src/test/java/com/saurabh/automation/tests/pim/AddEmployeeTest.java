package com.saurabh.automation.tests.pim;

import com.saurabh.automation.base.BaseTest;
import com.saurabh.automation.pages.AddEmployeePage;
import com.saurabh.automation.pages.LoginPage;
import io.qameta.allure.*;
import org.testng.annotations.Test;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@Epic("OrangeHRM")
@Feature("PIM")
@Story("Add Employee")
public class AddEmployeeTest extends BaseTest {

    private static final String USERNAME = "Admin";
    private static final String PASSWORD = "admin123";
    @Test(description = "P-02: Required errors shown when first and last name are blank")
    @Severity(SeverityLevel.NORMAL)
    public void shouldShowRequiredErrorsWhenNamesAreBlank() {
        AddEmployeePage addEmployeePage = new LoginPage(page())
                .open()
                .loginAs(USERNAME, PASSWORD)
                .openPim()
                .clickAddEmployee()
                .clickSaveExpectingErrors();
        assertThat(addEmployeePage.firstNameRequiredError()).hasText("Required");
        assertThat(addEmployeePage.lastNameRequiredError()).hasText("Requiredd");
        assertThat(page()).hasURL(Pattern.compile(".*/pim/addEmployee"));
    }

    }

