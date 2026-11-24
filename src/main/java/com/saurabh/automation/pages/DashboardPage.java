package com.saurabh.automation.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

/**
 * Minimal page object for the OrangeHRM dashboard page.
 *
 * <p>Receives its {@link Page} through the constructor only - it never
 * touches {@code PlaywrightManager} or any {@link ThreadLocal} state, and it
 * performs no assertions. Elements that tests need to verify are exposed as
 * {@link Locator}s for Playwright's web-first assertions.</p>
 */
public final class DashboardPage {

    private final Page page;
    private final Locator sidebar;
    private final Locator dashboardHeading;
    private final Locator userDropdown;
    private final Locator loggedInUserName;
    private final Locator logoutLink;

    public DashboardPage(Page page) {
        this.page = page;
        this.sidebar = page.locator("aside");
        this.dashboardHeading = page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Dashboard"));
        this.userDropdown = page.locator(".oxd-userdropdown-tab");
        this.loggedInUserName = userDropdown.locator(".oxd-userdropdown-name");
        this.logoutLink = page.getByRole(
                AriaRole.MENUITEM,
                new Page.GetByRoleOptions().setName("Logout")
        );
    }

    /**
     * @return the "Dashboard" page heading
     */
    public Locator heading() {
        return dashboardHeading;
    }

    /**
     * @return the logged-in user's name shown in the user dropdown
     */
    public Locator loggedInUserName() {
        return loggedInUserName;
    }

    public LoginPage logout() {
        userDropdown.click();
        logoutLink.click();

        return new LoginPage(page);
    }

    public PimPage openPim() {
        menuItem("PIM").click();
        return new PimPage(page);
    }

    /**
     * @param name the exact accessible name of the sidebar menu item
     * @return the sidebar menu link with that name
     */
    private Locator menuItem(String name) {
        return sidebar.getByRole(AriaRole.LINK, new Locator.GetByRoleOptions().setName(name).setExact(true));
    }
}
