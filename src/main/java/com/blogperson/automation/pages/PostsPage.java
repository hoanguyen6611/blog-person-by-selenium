package com.blogperson.automation.pages;

import com.blogperson.automation.base.BasePage;
import com.blogperson.automation.pages.components.FooterComponent;
import com.blogperson.automation.pages.components.HeaderComponent;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.List;

/**
 * Posts listing page: /en/posts, /en/posts?sort=trending, /en/posts?sort=popular.
 *
 * Assumptions (the exact rendered post-card markup could not be inspected because
 * the list is fetched client-side and only ever showed a "Loading..." placeholder
 * in the static HTML snapshot used to build these locators):
 * - Filter checkboxes (Newest/Most Popular/Trending/Oldest) are located by their
 *   visible label text, not by index, so they remain valid even if AntD's generated
 *   class names (e.g. "css-xxxxxx") change between deployments.
 * - Post count is intentionally NOT asserted anywhere (API-driven, can change).
 * - Search/filter side effects are verified via "did the loading indicator cycle and
 *   did the page stay usable", not via exact result content, per the same reasoning.
 */
public class PostsPage extends BasePage {

    public final HeaderComponent header;
    public final FooterComponent footer;

    private static final By HEADING = By.xpath("//h1[normalize-space()='Development Blog']");
    private static final By MOBILE_FILTER_OR_SEARCH_BUTTON =
            By.xpath("//button[normalize-space()='Filter or Search']");
    private static final By SEARCH_INPUT = By.cssSelector("input[placeholder='Search a post ...']");
    private static final By CATEGORY_ALL_LINK = By.xpath("//a[normalize-space()='All' and @href='/posts']");
    private static final By LOADING_INDICATOR_CONTAINER = By.cssSelector("div.w-\\[80\\%\\]");
    private static final String LOADING_TEXT = "Loading...";

    public PostsPage(WebDriver driver) {
        super(driver);
        this.header = new HeaderComponent(driver);
        this.footer = new FooterComponent(driver);
    }

    public boolean isLoaded() {
        return isDisplayed(HEADING);
    }

    public String getHeadingText() {
        return textOf(HEADING);
    }

    public boolean isSearchInputDisplayed() {
        return isDisplayed(SEARCH_INPUT);
    }

    public String getSearchInputPlaceholder() {
        return find(SEARCH_INPUT).getAttribute("placeholder");
    }

    public boolean isMobileFilterOrSearchButtonDisplayed() {
        return !driver.findElements(MOBILE_FILTER_OR_SEARCH_BUTTON).isEmpty();
    }

    public void clickMobileFilterOrSearchButton() {
        click(MOBILE_FILTER_OR_SEARCH_BUTTON);
    }

    public boolean isCategoryAllDisplayed() {
        return isDisplayed(CATEGORY_ALL_LINK);
    }

    private By filterCheckboxLabel(String label) {
        return By.xpath("//label[contains(@class,'ant-checkbox-wrapper')][.//span[normalize-space()='"
                + label + "']]");
    }

    public boolean isFilterOptionDisplayed(String label) {
        return isDisplayed(filterCheckboxLabel(label));
    }

    public void selectFilter(String label) {
        click(filterCheckboxLabel(label));
    }

    public void typeInSearch(String keyword) {
        type(SEARCH_INPUT, keyword);
    }

    public String getSearchInputValue() {
        return find(SEARCH_INPUT).getAttribute("value");
    }

    /** True once every "Loading..." placeholder inside the post list container is gone. */
    public boolean waitForListToFinishLoading() {
        return wait.waitForInvisibleText(LOADING_INDICATOR_CONTAINER, LOADING_TEXT);
    }

    /** Best-effort settle: wait briefly for the list to leave the loading state after an action. */
    public void waitForListToSettle(Duration timeout) {
        new com.blogperson.automation.utils.WaitUtils(driver, timeout)
                .waitForInvisibleText(LOADING_INDICATOR_CONTAINER, LOADING_TEXT);
    }

    public boolean isNoUnexpectedBrowserAlertPresent() {
        try {
            driver.switchTo().alert();
            return false;
        } catch (org.openqa.selenium.NoAlertPresentException e) {
            return true;
        }
    }

    public List<WebElement> getVisibleFilterLabels() {
        return driver.findElements(By.cssSelector("label.ant-checkbox-wrapper span.ant-checkbox-label span"));
    }
}
