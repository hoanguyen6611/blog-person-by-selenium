package com.blogperson.automation.pages.components;

import com.blogperson.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.time.Duration;

/**
 * Footer is present on every page (verified on Home, Posts, About, Info, CMS).
 * Locators use the footer's stable relative hrefs (/about, /contact, /privacy).
 * These are client-side route changes, so every click waits for the resulting
 * URL change rather than asserting on it immediately after click().
 */
public class FooterComponent {

    private static final By FOOTER = By.tagName("footer");
    private static final By ABOUT_LINK = By.cssSelector("footer a[href='/about']");
    private static final By CONTACT_LINK = By.cssSelector("footer a[href='/contact']");
    private static final By PRIVACY_LINK = By.cssSelector("footer a[href='/privacy']");
    private static final By LOGO_LINK = By.cssSelector("footer a[href='/']");

    private final WebDriver driver;
    private final WaitUtils wait;

    public FooterComponent(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    public boolean isDisplayed() {
        return !driver.findElements(FOOTER).isEmpty() && driver.findElement(FOOTER).isDisplayed();
    }

    private void clickAndWaitForUrlChange(By locator) {
        String urlBeforeClick = driver.getCurrentUrl();
        wait.waitForClickable(locator).click();
        new WaitUtils(driver, Duration.ofSeconds(15)).until(d -> !d.getCurrentUrl().equals(urlBeforeClick));
    }

    public void clickAbout() {
        clickAndWaitForUrlChange(ABOUT_LINK);
    }

    public void clickContact() {
        clickAndWaitForUrlChange(CONTACT_LINK);
    }

    public void clickPrivacyPolicy() {
        clickAndWaitForUrlChange(PRIVACY_LINK);
    }

    public void clickLogo() {
        clickAndWaitForUrlChange(LOGO_LINK);
    }
}
