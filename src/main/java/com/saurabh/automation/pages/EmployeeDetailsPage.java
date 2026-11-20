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
    private final Locator personalDetailsHeading;

    public EmployeeDetailsPage(Page page) {
        this.page = page;
        this.personalDetailsHeading = page.getByRole(
                AriaRole.HEADING,
                new Page.GetByRoleOptions().setName("Personal Details")
        );
    }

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
}
