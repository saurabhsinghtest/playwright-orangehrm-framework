package com.saurabh.automation.base;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.saurabh.automation.config.TestConfig;
import com.saurabh.automation.core.PlaywrightManager;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Base class for tests. Delegates all Playwright lifecycle management to
 * {@link PlaywrightManager} - tests must never create Playwright or Browser
 * objects directly.
 */
public abstract class BaseTest {

    /**
     * Web-first assertions retry for up to 10s (default is 5s) - the shared
     * OrangeHRM demo can be slow after navigation.
     */
    @BeforeSuite(alwaysRun = true)
    public void configureAssertions() {
        PlaywrightAssertions.setDefaultAssertionTimeout(10_000);
    }

    /**
     * Writes the run's real configuration to environment.properties so the
     * Allure report shows it in the "Environment" panel.
     */
    @BeforeSuite(alwaysRun = true)
    public void writeAllureEnvironment() throws IOException {
        Path resultsDir = Paths.get("target", "allure-results");
        Files.createDirectories(resultsDir);

        Properties env = new Properties();
        env.setProperty("Application", "OrangeHRM Demo");
        env.setProperty("Base.URL", TestConfig.baseUrl());
        env.setProperty("Browser", TestConfig.browser());
        env.setProperty("Headless", String.valueOf(TestConfig.headless()));
        env.setProperty("Java", System.getProperty("java.version"));
        env.setProperty("OS", System.getProperty("os.name"));

        try (OutputStream out = Files.newOutputStream(resultsDir.resolve("environment.properties"))) {
            env.store(out, "Allure environment");
        }
    }

    @BeforeMethod(alwaysRun = true)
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