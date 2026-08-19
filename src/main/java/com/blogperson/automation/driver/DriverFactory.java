package com.blogperson.automation.driver;

import com.blogperson.automation.utils.ConfigReader;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

/**
 * Creates and disposes WebDriver instances. Each test thread owns exactly one
 * WebDriver via ThreadLocal, which is what makes parallel="methods"/"classes"
 * execution in testng.xml safe.
 */
public final class DriverFactory {

    private static final Logger log = LoggerFactory.getLogger(DriverFactory.class);
    private static final ThreadLocal<WebDriver> DRIVER_THREAD_LOCAL = new ThreadLocal<>();

    private DriverFactory() {
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER_THREAD_LOCAL.get();
        if (driver == null) {
            throw new IllegalStateException("WebDriver has not been initialized for this thread. Call initDriver() first.");
        }
        return driver;
    }

    public static WebDriver initDriver() {
        return initDriver(ConfigReader.getBrowser(), ConfigReader.isHeadless());
    }

    public static WebDriver initDriver(String browser, boolean headless) {
        WebDriver driver = createDriver(browser, headless);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.getPageLoadTimeoutSeconds()));
        if (headless) {
            // window().maximize() has no real screen to maximize to in headless mode and silently
            // collapses to a default ~800x600 viewport, which starves this site's scroll-triggered
            // fade-in sections of enough space to ever report as intersecting/visible. The
            // --window-size Chrome/Firefox arg passed in createDriver() already sets 1920x1080,
            // so headless just keeps that instead of calling maximize() over it.
            driver.manage().window().setSize(new org.openqa.selenium.Dimension(1920, 1080));
        } else {
            driver.manage().window().maximize();
        }
        DRIVER_THREAD_LOCAL.set(driver);
        log.info("Initialized {} driver (headless={}) on thread {}", browser, headless, Thread.currentThread().getName());
        return driver;
    }

    private static WebDriver createDriver(String browser, boolean headless) {
        switch (browser == null ? "chrome" : browser.trim().toLowerCase()) {
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (headless) {
                    firefoxOptions.addArguments("-headless");
                }
                firefoxOptions.addArguments("--width=1920", "--height=1080");
                return new FirefoxDriver(firefoxOptions);
            case "chrome":
            default:
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();
                if (headless) {
                    chromeOptions.addArguments("--headless=new");
                }
                chromeOptions.addArguments(
                        "--window-size=1920,1080",
                        "--disable-gpu",
                        "--no-sandbox",
                        "--disable-dev-shm-usage",
                        "--remote-allow-origins=*"
                );
                return new ChromeDriver(chromeOptions);
        }
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER_THREAD_LOCAL.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                DRIVER_THREAD_LOCAL.remove();
            }
            log.info("Quit driver on thread {}", Thread.currentThread().getName());
        }
    }
}
