package com.blogperson.automation.utils;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Saves a PNG screenshot under target/screenshots for a failed test.
 * File name pattern: {testName}_{yyyyMMdd_HHmmss}.png
 */
public final class ScreenshotUtils {

    private static final Logger log = LoggerFactory.getLogger(ScreenshotUtils.class);
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private ScreenshotUtils() {
    }

    public static File capture(WebDriver driver, String testName) {
        if (!(driver instanceof TakesScreenshot)) {
            log.warn("Driver does not support screenshots, skipping capture for {}", testName);
            return null;
        }
        try {
            File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File targetDir = new File(ConfigReader.getScreenshotDir());
            if (!targetDir.exists()) {
                targetDir.mkdirs();
            }
            String fileName = testName + "_" + LocalDateTime.now().format(TIMESTAMP) + ".png";
            File destination = new File(targetDir, fileName);
            FileUtils.copyFile(source, destination);
            log.info("Screenshot saved: {}", destination.getAbsolutePath());
            return destination;
        } catch (IOException e) {
            log.error("Failed to capture screenshot for {}", testName, e);
            return null;
        }
    }
}
