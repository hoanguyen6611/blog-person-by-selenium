package com.blogperson.automation.pages;

import com.blogperson.automation.base.BasePage;
import com.blogperson.automation.pages.components.FooterComponent;
import com.blogperson.automation.pages.components.HeaderComponent;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Home page (/en, /vi). All locators below were confirmed against the
 * server-rendered HTML of https://blog-person-fe.vercel.app/en on 2026-08-18.
 */
public class HomePage extends BasePage {

    public final HeaderComponent header;
    public final FooterComponent footer;

    private static final By HERO_TITLE = By.tagName("h1");
    private static final By HERO_DESCRIPTION =
            By.xpath("//h1[normalize-space()='Transform ideas into impact.']/following-sibling::p");
    private static final By START_WRITING_LINK = By.cssSelector("a[href='/write']");
    private static final By EXPLORE_CATEGORIES_HEADING =
            By.xpath("//h2[normalize-space()='Explore Categories']");
    private static final By FEATURED_POSTS_HEADING =
            By.xpath("//h2[normalize-space()='Featured Posts']");
    private static final By RECENT_POSTS_HEADING =
            By.xpath("//h2[normalize-space()='Recent Posts']");
    private static final By ALL_POSTS_LINK = By.cssSelector("a[aria-label='All posts']");

    public HomePage(WebDriver driver) {
        super(driver);
        this.header = new HeaderComponent(driver);
        this.footer = new FooterComponent(driver);
    }

    public boolean isLoaded() {
        return isDisplayed(HERO_TITLE) && (getCurrentUrl().contains("/en") || getCurrentUrl().contains("/vi"));
    }

    public String getHeroTitle() {
        return textOf(HERO_TITLE);
    }

    public String getHeroDescription() {
        return textOf(HERO_DESCRIPTION);
    }

    public boolean isStartWritingButtonDisplayed() {
        return isDisplayed(START_WRITING_LINK);
    }

    public void clickStartWriting() {
        clickAndWaitForUrlChange(START_WRITING_LINK);
    }

    public boolean isExploreCategoriesDisplayed() {
        return isDisplayed(EXPLORE_CATEGORIES_HEADING);
    }

    public boolean isFeaturedPostsDisplayed() {
        return isDisplayed(FEATURED_POSTS_HEADING);
    }

    public boolean isRecentPostsDisplayed() {
        return isDisplayed(RECENT_POSTS_HEADING);
    }

    public boolean isAllPostsLinkDisplayed() {
        return isDisplayed(ALL_POSTS_LINK);
    }

    public void clickAllPosts() {
        clickAndWaitForUrlChange(ALL_POSTS_LINK);
    }
}
