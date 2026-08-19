package com.blogperson.automation.pages;

import com.blogperson.automation.base.BasePage;
import com.blogperson.automation.pages.components.FooterComponent;
import com.blogperson.automation.pages.components.HeaderComponent;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * CMS area (/en/cms/personal and siblings). Verified against the server-rendered
 * HTML of an UNAUTHENTICATED visit on 2026-08-18: the sidebar menu is fully visible
 * even without a session, the main content area shows the plain text
 * "You are not logged in", and no client-side redirect to a login page occurs
 * (the CMS shell itself is public; only its data is gated).
 *
 * If a future deployment changes this to a hard redirect (e.g. to a Clerk sign-in
 * page), the sidebar/heading locators below will simply not be found and the
 * corresponding tests will fail loudly rather than silently pass - which is the
 * safest failure mode given this assumption.
 */
public class CmsPage extends BasePage {

    public final HeaderComponent header;
    public final FooterComponent footer;

    private static final By SIDEBAR_HEADING = By.xpath("//div[normalize-space()='CMS Blog']");
    private static final By NOT_LOGGED_IN_MESSAGE = By.xpath("//p[normalize-space()='You are not logged in']");
    // Confirmed live (authenticated, 2026-08-19): the personal dashboard renders a
    // "Total posts" stat that only exists once a real session/user is loaded.
    private static final By AUTHENTICATED_DASHBOARD_MARKER = By.xpath("//*[normalize-space()='Total posts']");

    private static final By DASHBOARD_PERSONAL_LINK = By.cssSelector("aside a[href='/cms/personal']");
    private static final By MY_POSTS_LINK = By.cssSelector("aside a[href='/cms/posts']");
    private static final By MY_POSTS_SCHEDULE_LINK = By.cssSelector("aside a[href='/cms/post-schedule']");
    private static final By SETTINGS_LINK = By.cssSelector("aside a[href='/cms/settings']");
    private static final By SAVE_POST_LINK = By.cssSelector("aside a[href='/cms/save-post']");

    public CmsPage(WebDriver driver) {
        super(driver);
        this.header = new HeaderComponent(driver);
        this.footer = new FooterComponent(driver);
    }

    public boolean isSidebarHeadingDisplayed() {
        return isDisplayed(SIDEBAR_HEADING);
    }

    public boolean isNotLoggedInMessageDisplayed() {
        return isDisplayed(NOT_LOGGED_IN_MESSAGE);
    }

    /**
     * Same check with no wait - for use right after some other condition has already
     * proven the page has settled (e.g. the authenticated dashboard is confirmed
     * displayed). Waiting here would be pointless since we already know the outcome.
     */
    public boolean isNotLoggedInMessageDisplayedNow() {
        return !driver.findElements(NOT_LOGGED_IN_MESSAGE).isEmpty();
    }

    public String getNotLoggedInMessageText() {
        return textOf(NOT_LOGGED_IN_MESSAGE);
    }

    public boolean isDashboardPersonalMenuItemDisplayed() {
        return isDisplayed(DASHBOARD_PERSONAL_LINK);
    }

    public boolean isMyPostsMenuItemDisplayed() {
        return isDisplayed(MY_POSTS_LINK);
    }

    public boolean isMyPostsScheduleMenuItemDisplayed() {
        return isDisplayed(MY_POSTS_SCHEDULE_LINK);
    }

    public boolean isSettingsMenuItemDisplayed() {
        return isDisplayed(SETTINGS_LINK);
    }

    public boolean isSavePostMenuItemDisplayed() {
        return isDisplayed(SAVE_POST_LINK);
    }

    public void clickMyPosts() {
        clickAndWaitForUrlChange(MY_POSTS_LINK);
    }

    public boolean isAuthenticatedDashboardDisplayed() {
        return isDisplayed(AUTHENTICATED_DASHBOARD_MARKER);
    }
}
