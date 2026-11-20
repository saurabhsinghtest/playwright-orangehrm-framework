package com.saurabh.automation.config;

/**
 * Central source of test configuration.
 *
 * <p>Resolution precedence for every value: system property -&gt; environment
 * variable -&gt; default. Only framework-wide execution settings belong here
 * (base URL, browser, headless) - page-specific paths must not be added.</p>
 */
public final class TestConfig {

    private static final String BASE_URL_DEFAULT = "https://opensource-demo.orangehrmlive.com";
    private static final String BROWSER_DEFAULT = "chromium";
    private static final String HEADLESS_DEFAULT = "false";

    private TestConfig() {
    }

    public static String baseUrl() {
        return resolve("baseUrl", "BASE_URL", BASE_URL_DEFAULT);
    }

    public static String browser() {
        return resolve("browser", "BROWSER", BROWSER_DEFAULT);
    }

    public static boolean headless() {
        return Boolean.parseBoolean(resolve("headless", "HEADLESS", HEADLESS_DEFAULT));
    }

    private static String resolve(String systemPropertyKey, String envVarKey, String defaultValue) {
        String systemProperty = System.getProperty(systemPropertyKey);
        if (systemProperty != null && !systemProperty.isBlank()) {
            return systemProperty;
        }

        String envVar = System.getenv(envVarKey);
        if (envVar != null && !envVar.isBlank()) {
            return envVar;
        }

        return defaultValue;
    }
}