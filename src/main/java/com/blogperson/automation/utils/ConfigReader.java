package com.blogperson.automation.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads config.properties once and exposes typed accessors.
 * Every value can be overridden with a matching -D system property,
 * e.g. {@code -Dbrowser=firefox} wins over the browser= entry in the file.
 */
public final class ConfigReader {

    private static final Logger log = LoggerFactory.getLogger(ConfigReader.class);
    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new IllegalStateException("config.properties not found on classpath");
            }
            PROPERTIES.load(in);
            log.info("Loaded config.properties");
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load config.properties", e);
        }
    }

    private ConfigReader() {
    }

    public static String get(String key) {
        return System.getProperty(key, PROPERTIES.getProperty(key));
    }

    private static String get(String key, String defaultValue) {
        String value = get(key);
        return value == null ? defaultValue : value;
    }

    public static String getBaseUrl() {
        String url = get("baseUrl");
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public static String getLanguage() {
        return get("language", "en");
    }

    /** Base URL with the default locale segment, e.g. https://host/en */
    public static String getLocalizedBaseUrl() {
        return getBaseUrl() + "/" + getLanguage();
    }

    public static String getBrowser() {
        return get("browser", "chrome").toLowerCase();
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(get("headless", "false"));
    }

    public static long getDefaultTimeoutSeconds() {
        return Long.parseLong(get("defaultTimeoutSeconds", "15"));
    }

    public static long getPageLoadTimeoutSeconds() {
        return Long.parseLong(get("pageLoadTimeoutSeconds", "30"));
    }

    public static String getScreenshotDir() {
        return get("screenshotDir", "target/screenshots");
    }

    /**
     * Off by default: failures already always capture a screenshot (see TestListener).
     * Enable with -Dscreenshot.onPass=true (or screenshot.onPass=true in config.properties)
     * to additionally capture and attach one for every passing test too - useful for a visual
     * record of a full run, at the cost of one extra screenshot per test.
     */
    public static boolean isScreenshotOnPassEnabled() {
        return Boolean.parseBoolean(get("screenshot.onPass", "false"));
    }

    /**
     * Credentials for the "authenticated" TestNG group (CMS login flow). Deliberately NOT
     * read from config.properties at all - only from a -D system property or an environment
     * variable - so a real password can never end up committed to source control by accident.
     * Resolution order: -Dcms.username / -Dcms.password, then CMS_USERNAME / CMS_PASSWORD env vars.
     */
    public static String getCmsUsername() {
        return firstNonBlank(System.getProperty("cms.username"), System.getenv("CMS_USERNAME"));
    }

    public static String getCmsPassword() {
        return firstNonBlank(System.getProperty("cms.password"), System.getenv("CMS_PASSWORD"));
    }

    public static boolean hasCmsCredentials() {
        return getCmsUsername() != null && getCmsPassword() != null;
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}
