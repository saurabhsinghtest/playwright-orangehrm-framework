package com.saurabh.automation.config;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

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
    private static final Path SECRETS_FILE = Paths.get("secrets.properties");
    private static final Properties SECRETS = loadSecrets();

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

    public static String username() {
        return resolveRequired("appUsername", "APP_USERNAME");
    }

    public static String password() {
        return resolveRequired("appPassword", "APP_PASSWORD");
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
    /** system property -> env variable -> secrets.properties -> fail with a clear message. */
    private static String resolveRequired(String key, String envVarKey) {
        String value = resolve(key, envVarKey, SECRETS.getProperty(key));
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing '" + key + "'. Set environment variable "
                    + envVarKey + ", pass -D" + key + "=..., or add it to secrets.properties "
                    + "(copy secrets.properties.example).");
        }
        return value;
    }

    private static Properties loadSecrets() {
        Properties properties = new Properties();
        if (Files.exists(SECRETS_FILE)) {
            try (Reader reader = Files.newBufferedReader(SECRETS_FILE)) {
                properties.load(reader);
            } catch (IOException e) {
                throw new UncheckedIOException("Could not read " + SECRETS_FILE.toAbsolutePath(), e);
            }
        }
        return properties;
    }
}