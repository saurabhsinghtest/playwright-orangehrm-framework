package com.saurabh.automation.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;

/**
 * Page object for the OrangeHRM employee details page (the "Personal
 * Details" tab landed on after saving a new employee from {@link
 * AddEmployeePage}).
 *
 * <p>Receives its {@link Page} through the constructor only - it never
 * touches {@code PlaywrightManager} or any {@link ThreadLocal} state, and it
 * performs no assertions.</p>
 */
public final class EmployeeDetailsPage {

    private final Page page;

    // --- Page state ---
    private final Locator personalDetailsHeading;
    private final Locator formLoader;
    private final Locator successToast;                 // NEW
    private final Locator employeeListTab;              // NEW

    // --- Employee full name ---
    private final Locator firstNameInput;
    private final Locator middleNameInput;
    private final Locator lastNameInput;

    // --- IDs and license ---
    private final Locator employeeIdInput;
    private final Locator otherIdInput;
    private final Locator driversLicenseNumberInput;
    private final Locator licenseExpiryDateInput;
    private final Locator licenseExpiryCalendarButton;

    // --- Personal info ---
    private final Locator nationalityDropdown;
    private final Locator maritalStatusDropdown;
    private final Locator dateOfBirthInput;
    private final Locator dateOfBirthCalendarButton;
    private final Locator maleRadioButton;              // the real <input>: use for isChecked()
    private final Locator femaleRadioButton;
    private final Locator maleRadioLabel;               // NEW: clickable label
    private final Locator femaleRadioLabel;             // NEW
    private final Locator personalDetailsSaveButton;

    // --- Custom fields ---
    private final Locator bloodTypeDropdown;
    private final Locator testFieldInput;
    private final Locator customFieldsSaveButton;

    // --- Attachments ---
    private final Locator addAttachmentButton;

    public EmployeeDetailsPage(Page page) {
        this.page = page;

        // --- Page state ---
        this.personalDetailsHeading = page.getByRole(AriaRole.HEADING,
                new Page.GetByRoleOptions().setName("Personal Details"));
        this.formLoader = page.locator(".oxd-form-loader");
        this.successToast = page.locator(".oxd-toast--success .oxd-text--toast-message");   // NEW
        this.employeeListTab = page.getByRole(AriaRole.LINK,                                 // NEW
                new Page.GetByRoleOptions().setName("Employee List").setExact(true));

        // --- Employee full name ---
        this.firstNameInput  = page.getByPlaceholder("First Name");
        this.middleNameInput = page.getByPlaceholder("Middle Name");
        this.lastNameInput   = page.getByPlaceholder("Last Name");

        // --- IDs and license ---
        this.employeeIdInput             = fieldGroup("Employee Id").locator("input");
        this.otherIdInput                = fieldGroup("Other Id").locator("input");
        this.driversLicenseNumberInput   = fieldGroup("Driver's License Number").locator("input");   // CHANGED
        this.licenseExpiryDateInput      = fieldGroup("License Expiry Date").locator("input");
        this.licenseExpiryCalendarButton = fieldGroup("License Expiry Date").locator(".oxd-date-input-icon");

        // --- Personal info ---
        this.nationalityDropdown       = fieldGroup("Nationality").locator(".oxd-select-text");
        this.maritalStatusDropdown     = fieldGroup("Marital Status").locator(".oxd-select-text");
        this.dateOfBirthInput          = fieldGroup("Date of Birth").locator("input");
        this.dateOfBirthCalendarButton = fieldGroup("Date of Birth").locator(".oxd-date-input-icon");
        this.maleRadioButton   = page.getByLabel("Male", new Page.GetByLabelOptions().setExact(true));
        this.femaleRadioButton = page.getByLabel("Female", new Page.GetByLabelOptions().setExact(true));
        this.maleRadioLabel    = page.locator("label")                                       // NEW
                .getByText("Male", new Locator.GetByTextOptions().setExact(true));
        this.femaleRadioLabel  = page.locator("label")                                       // NEW
                .getByText("Female", new Locator.GetByTextOptions().setExact(true));
        this.personalDetailsSaveButton = formContaining("Nationality")
                .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Save"));

        // --- Custom fields ---
        this.bloodTypeDropdown      = fieldGroup("Blood Type").locator(".oxd-select-text");
        this.testFieldInput         = fieldGroup("Test_Field").locator("input");
        this.customFieldsSaveButton = formContaining("Blood Type")
                .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Save"));

        // --- Attachments ---
        this.addAttachmentButton = page.locator(".orangehrm-attachment")
                .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Add"));
    }

    // =====================================================================
    // Existing (kept for P-01)
    // =====================================================================

    /**
     * @return whether the "Personal Details" heading became visible, waiting
     * for the post-save navigation to complete
     */
    public boolean isDisplayed() {
        try {
            personalDetailsHeading.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
            return true;
        } catch (PlaywrightException timedOut) {
            return false;
        }
    }

    // =====================================================================
    // Actions                                                        // NEW
    // =====================================================================

    /** Waits until the form data has loaded - typing earlier gets overwritten. */
    public EmployeeDetailsPage waitForFormLoaded() {
        personalDetailsHeading.waitFor();
        formLoader.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
        return this;
    }

    public EmployeeDetailsPage enterDriversLicense(String number) {
        driversLicenseNumberInput.fill(number);
        return this;
    }

    /** @param date in OrangeHRM's format yyyy-dd-mm, e.g. "1990-15-05" */
    public EmployeeDetailsPage enterDateOfBirth(String date) {
        dateOfBirthInput.fill(date);
        return this;
    }

    public EmployeeDetailsPage selectNationality(String nationality) {
        selectOption(nationalityDropdown, nationality);
        return this;
    }

    public EmployeeDetailsPage selectMaritalStatus(String maritalStatus) {
        selectOption(maritalStatusDropdown, maritalStatus);
        return this;
    }

    /** Clicks the label, because the styled span covers the real radio input. */
    public EmployeeDetailsPage selectGender(String gender) {
        if ("Male".equalsIgnoreCase(gender)) {
            maleRadioLabel.click();
        } else if ("Female".equalsIgnoreCase(gender)) {
            femaleRadioLabel.click();
        } else {
            throw new IllegalArgumentException("Unsupported gender: " + gender);
        }
        return this;
    }

    public EmployeeDetailsPage savePersonalDetails() {
        personalDetailsSaveButton.click();
        return this;
    }

    /** Goes back to PIM > Employee List. */
    public PimPage openEmployeeList() {
        employeeListTab.click();
        page.waitForURL("**/pim/viewEmployeeList");
        return new PimPage(page);
    }

    // =====================================================================
    // Locators exposed for assertions                                 // NEW
    // =====================================================================

    public Locator heading()                   { return personalDetailsHeading; }
    public Locator successToast()              { return successToast; }
    public Locator driversLicenseNumberInput() { return driversLicenseNumberInput; }
    public Locator dateOfBirthInput()          { return dateOfBirthInput; }
    public Locator nationalityDropdown()       { return nationalityDropdown; }
    public Locator maritalStatusDropdown()     { return maritalStatusDropdown; }
    public Locator maleRadioButton()           { return maleRadioButton; }
    public Locator femaleRadioButton()         { return femaleRadioButton; }

    // =====================================================================
    // Private helpers
    // =====================================================================

    /**
     * Returns the field container (.oxd-input-group) whose label text is exactly {@code label}.
     * Use it to find the input, dropdown or calendar button that belongs to that label.
     */
    private Locator fieldGroup(String label) {
        return page.locator(".oxd-input-group")
                .filter(new Locator.FilterOptions()
                        .setHas(page.locator("label")
                                .getByText(label, new Locator.GetByTextOptions().setExact(true))));
    }

    /** The {@code <form>} containing the given exact text - tells the two Save buttons apart. */
    private Locator formContaining(String text) {
        return page.locator("form").filter(new Locator.FilterOptions()
                .setHas(page.getByText(text, new Page.GetByTextOptions().setExact(true))));
    }

    /** Opens an OrangeHRM custom dropdown and picks the option with the exact text. */
    private void selectOption(Locator dropdown, String option) {
        dropdown.click();
        page.getByRole(AriaRole.OPTION,
                new Page.GetByRoleOptions().setName(option).setExact(true)).click();
    }
}