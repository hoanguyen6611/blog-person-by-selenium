package com.blogperson.automation.base;

import com.blogperson.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Thin superclass every Page Object extends. Deliberately kept small:
 * it only knows how to find/click/type/read and to expose WaitUtils.
 * Page-specific business logic lives in the Page Object itself, and
 * navigation/business components (header, footer) are composed in,
 * not inherited, so this class never grows into a god-object.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WaitUtils wait;
    protected final Logger log = LoggerFactory.getLogger(getClass());

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    protected WebElement find(By locator) {
        return wait.waitForVisible(locator);
    }

    protected List<WebElement> findAll(By locator) {
        return wait.waitForAllVisible(locator);
    }

    protected void click(By locator) {
        wait.waitForClickable(locator).click();
    }

    /**
     * Clicks a link/button that triggers a client-side (Next.js) route change and waits
     * for the URL to actually change before returning - a plain click() returns as soon
     * as the DOM event fires, before the router has finished navigating.
     */
    protected void clickAndWaitForUrlChange(By locator) {
        String urlBeforeClick = driver.getCurrentUrl();
        wait.waitForClickable(locator).click();
        wait.until(d -> !d.getCurrentUrl().equals(urlBeforeClick));
    }

    protected void type(By locator, String text) {
        WebElement element = wait.waitForVisible(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected String textOf(By locator) {
        return find(locator).getText();
    }

    /**
     * Waits (up to the default timeout) for the element to become visible and returns
     * true, or returns false if it never does - it deliberately does not throw, so
     * callers can use it as a plain boolean assertion input. Several sections on this
     * site render with an initial "opacity:0" style that a fade-in animation clears
     * shortly after mount; an instant, un-waited check would be racy against that.
     */
    protected boolean isDisplayed(By locator) {
        try {
            return wait.waitForVisible(locator).isDisplayed();
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public String getTitle() {
        return driver.getTitle();
    }

    public void open(String url) {
        driver.get(url);
        wait.waitForPageLoaded();
    }

    public void refresh() {
        driver.navigate().refresh();
        wait.waitForPageLoaded();
    }

    public void navigateBack() {
        driver.navigate().back();
        wait.waitForPageLoaded();
    }

    public void navigateForward() {
        driver.navigate().forward();
        wait.waitForPageLoaded();
    }

    /** True if the document is wider than the viewport, i.e. an unwanted horizontal scrollbar would appear. */
    public boolean hasHorizontalOverflow() {
        Long scrollWidth = (Long) ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript("return document.documentElement.scrollWidth;");
        Long clientWidth = (Long) ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript("return document.documentElement.clientWidth;");
        log.debug("scrollWidth={} clientWidth={}", scrollWidth, clientWidth);
        return scrollWidth > clientWidth;
    }
}
