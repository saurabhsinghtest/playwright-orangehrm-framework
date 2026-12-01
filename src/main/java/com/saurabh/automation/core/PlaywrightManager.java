package com.saurabh.automation.core;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.saurabh.automation.config.TestConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.microsoft.playwright.Tracing;
import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class PlaywrightManager {

    private static final Logger log =
            LoggerFactory.getLogger(PlaywrightManager.class);

    private static final ThreadLocal<Playwright> PLAYWRIGHT =
            new ThreadLocal<>();

    private static final ThreadLocal<Browser> BROWSER =
            new ThreadLocal<>();

    private static final ThreadLocal<BrowserContext> CONTEXT =
            new ThreadLocal<>();

    private static final ThreadLocal<Page> PAGE =
            new ThreadLocal<>();
    private static final Path SCREENSHOT_DIR = Paths.get("target", "screenshots");
    private static final Path TRACE_DIR = Paths.get("target", "traces");

    private PlaywrightManager() {
    }

    public static void initialize() {

        log.info("Initializing Playwright");

        try {

            Playwright playwright = Playwright.create();
            PLAYWRIGHT.set(playwright);

            log.info(
                    "Launching browser: {}, headless: {}",
                    TestConfig.browser(),
                    TestConfig.headless()
            );

            Browser browser = launchBrowser(playwright);
            BROWSER.set(browser);

            log.info("Browser launched successfully");

            BrowserContext context =
                    browser.newContext();

            CONTEXT.set(context);

            log.info("Browser context created successfully");
            CONTEXT.set(context);

            log.info("Browser context created successfully");

            context.tracing().start(new Tracing.StartOptions()
                    .setScreenshots(true)
                    .setSnapshots(true));

            log.info("Tracing started");

            Page page =
                    context.newPage();

            PAGE.set(page);

            log.info("New Playwright page created successfully");

        } catch (Exception exception) {

            log.error(
                    "Failed to initialize Playwright resources",
                    exception
            );

            cleanup();

            throw exception;
        }
    }

    private static Browser launchBrowser(Playwright playwright) {

        BrowserType.LaunchOptions options =
                new BrowserType.LaunchOptions()
                        .setHeadless(TestConfig.headless());

        return switch (TestConfig.browser().toLowerCase()) {

            case "chromium" ->
                    playwright.chromium().launch(options);

            case "firefox" ->
                    playwright.firefox().launch(options);

            case "webkit" ->
                    playwright.webkit().launch(options);

            default ->
                    throw new IllegalArgumentException(
                            "Unsupported browser: "
                                    + TestConfig.browser()
                    );
        };
    }

    public static Page page() {

        Page page = PAGE.get();

        if (page == null) {
            throw new IllegalStateException(
                    "Playwright Page has not been initialized"
            );
        }

        return page;
    }
    public static void captureFailureArtifacts(String testName) {

        String fileName = testName + "_" + System.currentTimeMillis();

        try {
            Page page = PAGE.get();
            if (page != null) {
                Path screenshotPath = SCREENSHOT_DIR.resolve(fileName + ".png");
                byte[] png = page.screenshot(new Page.ScreenshotOptions()
                        .setPath(screenshotPath)
                        .setFullPage(true));
                Allure.attachment("Screenshot on failure", "image/png",
                        new ByteArrayInputStream(png),
                        AttachmentOptions.withFileExtension("png"));
                Allure.attachment("Page URL", page.url());
                log.info("Failure screenshot saved: {}", screenshotPath);
            }
        } catch (Exception exception) {
            log.warn("Could not capture failure screenshot", exception);
        }

        try {
            BrowserContext context = CONTEXT.get();
            if (context != null) {
                Path tracePath = TRACE_DIR.resolve(fileName + ".zip");
                context.tracing().stop(new Tracing.StopOptions().setPath(tracePath));
                try (InputStream trace = Files.newInputStream(tracePath)) {
                    Allure.attachment("Playwright trace", "application/zip", trace,
                            AttachmentOptions.withFileExtension("zip"));
                }
                log.info("Failure trace saved: {}", tracePath);
            }
        } catch (Exception exception) {
            log.warn("Could not save failure trace", exception);
        }
    }

    /**
     * Stops tracing without saving anything (used when a test passes).
     */
    public static void discardTrace() {
        try {
            if (CONTEXT.get() != null) {
                CONTEXT.get().tracing().stop();
            }
        } catch (Exception exception) {
            log.warn("Could not stop tracing", exception);
        }
    }
    public static void cleanup() {

        log.info("Starting Playwright cleanup");

        try {

            if (PAGE.get() != null) {
                PAGE.get().close();
                log.debug("Page closed");
            }

        } catch (Exception exception) {

            log.warn(
                    "Unable to close Playwright page cleanly",
                    exception
            );

        } finally {

            try {

                if (CONTEXT.get() != null) {
                    CONTEXT.get().close();
                    log.debug("Browser context closed");
                }

            } catch (Exception exception) {

                log.warn(
                        "Unable to close browser context cleanly",
                        exception
                );

            } finally {

                try {

                    if (BROWSER.get() != null) {
                        BROWSER.get().close();
                        log.debug("Browser closed");
                    }

                } catch (Exception exception) {

                    log.warn(
                            "Unable to close browser cleanly",
                            exception
                    );

                } finally {

                    try {

                        if (PLAYWRIGHT.get() != null) {
                            PLAYWRIGHT.get().close();
                            log.debug("Playwright closed");
                        }

                    } catch (Exception exception) {

                        log.warn(
                                "Unable to close Playwright cleanly",
                                exception
                        );

                    } finally {

                        PAGE.remove();
                        CONTEXT.remove();
                        BROWSER.remove();
                        PLAYWRIGHT.remove();

                        log.info(
                                "Playwright resources cleaned up successfully"
                        );
                    }
                }
            }
        }
    }
}