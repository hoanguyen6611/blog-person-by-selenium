package com.blogperson.automation.pages;

import com.blogperson.automation.base.BasePage;
import com.blogperson.automation.pages.components.FooterComponent;
import com.blogperson.automation.pages.components.HeaderComponent;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * About page (/en/about).
 *
 * Assumption: as of 2026-08-18 the page body renders only the placeholder text
 * "AboutPage" - the content appears unfinished. Per the task's own instruction not
 * to assert content that is likely to change, this Page Object exposes only
 * structural checks (main content container present, header/footer still work)
 * and deliberately does NOT assert any specific copy.
 */
public class AboutPage extends BasePage {

    public final HeaderComponent header;
    public final FooterComponent footer;

    private static final By MAIN_CONTENT = By.tagName("main");

    public AboutPage(WebDriver driver) {
        super(driver);
        this.header = new HeaderComponent(driver);
        this.footer = new FooterComponent(driver);
    }

    public boolean isMainContentDisplayed() {
        return isDisplayed(MAIN_CONTENT);
    }
}
