package com.blogperson.automation.tests.listeners;

import com.blogperson.automation.driver.DriverFactory;
import com.blogperson.automation.utils.ConfigReader;
import com.blogperson.automation.utils.ScreenshotUtils;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;

/**
 * Reports test lifecycle events to the log. Always captures a screenshot (to
 * target/screenshots and as an Allure attachment) on failure; also does the same
 * on success when -Dscreenshot.onPass=true (off by default - see ConfigReader).
 * Registered globally via testng.xml's &lt;listeners&gt; block.
 */
public class TestListener implements ITestListener {

    private static final Logger log = LoggerFactory.getLogger(TestListener.class);

    @Override
    public void onStart(ITestContext context) {
        log.info("=== Suite started: {} ===", context.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        log.info("=== Suite finished: {} === passed={} failed={} skipped={}",
                context.getName(),
                context.getPassedTests().size(),
                context.getFailedTests().size(),
                context.getSkippedTests().size());
    }

    @Override
    public void onTestStart(ITestResult result) {
        log.info(">>> Starting test: {}", testName(result));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("<<< PASSED: {}", testName(result));
        if (ConfigReader.isScreenshotOnPassEnabled()) {
            captureAndAttachScreenshot(testName(result), "pass");
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        log.error("<<< FAILED: {}", testName(result), result.getThrowable());
        captureAndAttachScreenshot(testName(result), "failure");
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("<<< SKIPPED: {} - {}", testName(result), result.getThrowable() == null
                ? "no reason provided" : result.getThrowable().getMessage());
    }

    private String testName(ITestResult result) {
        return result.getTestClass().getName() + "." + result.getMethod().getMethodName();
    }

    private void captureAndAttachScreenshot(String testName, String outcome) {
        WebDriver driver;
        try {
            driver = DriverFactory.getDriver();
        } catch (IllegalStateException e) {
            log.warn("No active driver for {}, cannot capture screenshot", testName);
            return;
        }

        File screenshotFile = ScreenshotUtils.capture(driver, testName.replace('.', '_') + "_" + outcome);
        attachToAllure(driver, screenshotFile, testName, outcome);
    }

    private void attachToAllure(WebDriver driver, File screenshotFile, String testName, String outcome) {
        try (InputStream attachmentStream = screenshotFile != null
                ? new FileInputStream(screenshotFile)
                : new ByteArrayInputStream(((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES))) {
            Allure.addAttachment("Screenshot on " + outcome + " - " + testName, attachmentStream);
        } catch (FileNotFoundException e) {
            log.error("Screenshot file disappeared before it could be attached to Allure", e);
        } catch (Exception e) {
            log.error("Failed to attach screenshot to Allure report for {}", testName, e);
        }
    }
}
