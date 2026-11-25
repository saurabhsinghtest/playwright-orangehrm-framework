package com.saurabh.automation.base;

import com.microsoft.playwright.Page;
import com.saurabh.automation.core.PlaywrightManager;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Base class for tests. Delegates all Playwright lifecycle management to
 * {@link PlaywrightManager} - tests must never create Playwright or Browser
 * objects directly.
 */
public abstract class BaseTest {

    @BeforeMethod
    public void setUp() {
        PlaywrightManager.initialize();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            PlaywrightManager.captureFailureArtifacts(result.getMethod().getMethodName());
        } else {
            PlaywrightManager.discardTrace();
        }
        PlaywrightManager.cleanup();
    }

    protected Page page() {
        return PlaywrightManager.page();
    }
}