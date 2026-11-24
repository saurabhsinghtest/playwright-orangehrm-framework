package com.saurabh.automation.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import java.nio.file.Path;

public final class AddEmployeePage {

    private final Page page;

    // Locators
    private final Locator firstNameInput;
    private final Locator middleNameInput;
    private final Locator lastNameInput;
    private final Locator employeeIdInput;
    private final Locator profilePhotoInput;
    private final Locator createLoginDetailsToggle;
    private final Locator saveButton;
    private final Locator cancelButton;
    private final Locator successMessage;
    private final Locator firstNameRequiredError;
    private final Locator lastNameRequiredError;


    public AddEmployeePage(Page page) {
        this.page = page;

        this.firstNameInput =
                page.getByPlaceholder("First Name");

        this.middleNameInput =
                page.getByPlaceholder("Middle Name");

        this.lastNameInput =
                page.getByPlaceholder("Last Name");

        this.employeeIdInput =
                page.locator("div.oxd-input-group")
                        .filter(new Locator.FilterOptions().setHasText("Employee Id"))
                        .locator("input");

        this.profilePhotoInput =
                page.locator("input[type='file']");

        this.createLoginDetailsToggle =
                page.locator("div.oxd-switch-wrapper");

        this.saveButton =
                page.getByRole(
                        AriaRole.BUTTON,
                        new Page.GetByRoleOptions().setName("Save")
                );

        this.cancelButton =
                page.getByRole(
                        AriaRole.BUTTON,
                        new Page.GetByRoleOptions().setName("Cancel")
                );

        this.successMessage = page
                .locator(".oxd-toast--success")
                .locator(".oxd-text--toast-message");

        this.firstNameRequiredError = firstNameInput
                .locator("xpath=../..")
                .locator(".oxd-input-field-error-message");

        this.lastNameRequiredError = lastNameInput
                .locator("xpath=../..")
                .locator(".oxd-input-field-error-message");
    }

    // Actions

    public AddEmployeePage enterFirstName(String firstName) {
        firstNameInput.fill(firstName);
        return this;
    }

    public AddEmployeePage enterMiddleName(String middleName) {
        middleNameInput.fill(middleName);
        return this;
    }

    public AddEmployeePage enterLastName(String lastName) {
        lastNameInput.fill(lastName);
        return this;
    }

    public AddEmployeePage enterEmployeeId(String employeeId) {
        employeeIdInput.fill(employeeId);
        return this;
    }

    public AddEmployeePage uploadProfilePhoto(Path filePath) {
        profilePhotoInput.setInputFiles(filePath);
        return this;
    }

    public AddEmployeePage enableCreateLoginDetails() {
        createLoginDetailsToggle.click();
        return this;
    }

    public EmployeeDetailsPage clickSave() {
        saveButton.click();
        return new EmployeeDetailsPage(page);
    }

    public PimPage clickCancel() {
        cancelButton.click();
        return new PimPage(page);
    }

    public Locator getUpdatedSuccessfullyText() {
        return successMessage;

    }

    public Locator firstNameRequiredError() {
        return firstNameRequiredError;
    }

    public Locator lastNameRequiredError() {
        return lastNameRequiredError;
    }

    public AddEmployeePage clickSaveExpectingErrors() {
        saveButton.click();
        return this;
    }
}
