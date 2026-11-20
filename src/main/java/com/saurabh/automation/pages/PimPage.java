package com.saurabh.automation.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public final class PimPage {

    private final Page page;
    private final Locator employeeName;
    private final Locator addEmployeeButton;

    public PimPage(Page page) {
        this.page = page;
        this.employeeName = page.getByLabel("Employee Name");
        this.addEmployeeButton=page.getByRole(AriaRole.BUTTON,new Page.GetByRoleOptions().setName("Add"));

    }

    public AddEmployeePage clickAddEmployee() {
        addEmployeeButton.click();
        return new AddEmployeePage(page);
    }
}
