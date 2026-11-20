package com.saurabh.automation.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;

/**
 * Minimal page object for the OrangeHRM dashboard page.
 *
 * <p>Receives its {@link Page} through the constructor only - it never
 * touches {@code PlaywrightManager} or any {@link ThreadLocal} state, and it
 * performs no assertions.</p>
 */
public final class DashboardPage {

    private final Page page;
    private final Locator userDropdown;
    private final Locator logoutLink;
    private final Locator pimLink;

    public DashboardPage(Page page) {
        this.page = page;
        this.userDropdown = page.locator(".oxd-userdropdown-tab");
        this.pimLink=page.getByText("PIM");
;        this.logoutLink = page.getByRole(
                AriaRole.MENUITEM,
                new Page.GetByRoleOptions().setName("Logout")
        );
    }

    /**
     * @return whether the Dashboard heading became visible, waiting for the
     * post-login navigation to complete
     */
    public boolean isDisplayed() {
        Locator heading = page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Dashboard"));
        try {
            heading.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
            return true;
        } catch (PlaywrightException timedOut) {
            return false;
        }
    }

    public LoginPage logout() {
        userDropdown.click();
        logoutLink.click();

        return new LoginPage(page);
    }

    public PimPage openPim() {
        pimLink.click();
        return new PimPage(page);
    }
}
