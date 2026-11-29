package com.saurabh.automation.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import java.util.regex.Pattern;

public final class PimPage {

    private final Page page;
    private final Locator employeeName;
    private final Locator addEmployeeButton;
    private final Locator employeeNameSearchInput;
    private final Locator searchButton;
    private final Locator resultRows;
    private final Locator recordsFoundText;
    private final Locator employeeIdInput;

    public PimPage(Page page) {
        this.page = page;
        this.employeeName = page.getByLabel("Employee Name");
        this.addEmployeeButton=page.getByRole(AriaRole.BUTTON,new Page.GetByRoleOptions().setName("Add"));
        this.employeeNameSearchInput = page.getByLabel("Employee Name", new Page.GetByLabelOptions().setExact(true));
        this.searchButton = page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Search").setExact(true));
        this.resultRows = page.locator(".oxd-table-body .oxd-table-row");
        this.recordsFoundText = page.getByText(Pattern.compile("Records? Found"));
        this.employeeIdInput= page.getByLabel("Employee Id", new Page.GetByLabelOptions().setExact(true));

    }

    public AddEmployeePage clickAddEmployee() {
        addEmployeeButton.click();
        return new AddEmployeePage(page);
    }
    /**
     * Types into Employee Name, picks the suggestion containing {@code suggestionContains},
     * and clicks Search. The "Searching...." placeholder is also an option, so we wait
     * for the option with OUR text, not just the first option.
     */
    public PimPage searchByEmployeeName(String textToType, String suggestionContains) {
        employeeNameSearchInput.pressSequentially(textToType,
                new Locator.PressSequentiallyOptions().setDelay(100));
        page.getByRole(AriaRole.OPTION)
                .filter(new Locator.FilterOptions().setHasText(suggestionContains))
                .click();
        searchButton.click();
        return this;
    }

    public PimPage searchByEmployeeId(String textToType) {
        employeeIdInput.pressSequentially(textToType,
                new Locator.PressSequentiallyOptions().setDelay(100));
        searchButton.click();
        return this;
    }
}
