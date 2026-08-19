package com.blogperson.automation.tests.base;

import com.blogperson.automation.driver.DriverFactory;
import com.blogperson.automation.pages.SignInPage;
import com.blogperson.automation.utils.ConfigReader;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Every test class extends this. It owns the WebDriver lifecycle only -
 * navigation and assertions belong to the test methods and Page Objects.
 * Driver creation/teardown reads browser/headless from ConfigReader, which in
 * turn honours -Dbrowser and -Dheadless system properties from the Maven CLI.
 */
public abstract class BaseTest {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DriverFactory.initDriver(ConfigReader.getBrowser(), ConfigReader.isHeadless());
        log.info("Test starting: driver ready");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
        log.info("Test finished: driver quit");
    }

    protected WebDriver getDriver() {
        return DriverFactory.getDriver();
    }

    protected String getBaseUrl() {
        return ConfigReader.getBaseUrl();
    }

    protected String getEnUrl() {
        return ConfigReader.getBaseUrl() + "/en";
    }

    protected String getViUrl() {
        return ConfigReader.getBaseUrl() + "/vi";
    }

    protected void openHomePage() {
        getDriver().get(getEnUrl());
    }

    /**
     * Signs in via /en/login using credentials from ConfigReader (never from a
     * tracked file - see ConfigReader#getCmsUsername/getCmsPassword). Skips the
     * test with a clear reason when no credentials are configured, which is what
     * keeps a default CI run (no secrets) green instead of failing the
     * "authenticated" group outright.
     */
    protected void loginWithConfiguredCredentials() {
        if (!ConfigReader.hasCmsCredentials()) {
            throw new SkipException(
                    "Skipped: no CMS test credentials configured. Provide -Dcms.username=... "
                            + "-Dcms.password=... (or CMS_USERNAME/CMS_PASSWORD env vars) to run this test.");
        }
        getDriver().get(getEnUrl() + "/login");
        new SignInPage(getDriver()).login(ConfigReader.getCmsUsername(), ConfigReader.getCmsPassword());
    }
}
