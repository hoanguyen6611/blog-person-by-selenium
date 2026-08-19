package com.blogperson.automation.pages;

import com.blogperson.automation.base.BasePage;
import com.blogperson.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.List;

/**
 * The /write post editor, confirmed live (authenticated) on 2026-08-19:
 * - title: input[name='title'], description: textarea[name='desc'] - plain,
 *   stable form attributes.
 * - body: a TipTap rich-text editor, i.e. a single [contenteditable='true'] div.
 * - category: an AntD Select. Its rc_select_N id is auto-generated per page
 *   mount order and NOT stable, so it is deliberately never used as a locator;
 *   instead this targets the select by its (English, currently unique)
 *   placeholder text "Select a category".
 * - Submitting is the "Create Post" button. A successful create redirects to
 *   the new post's public detail page (URL contains "/posts/"), and
 *   {@link #createPost} additionally waits for the post's own title text to
 *   render there, as extra confirmation.
 */
public class WritePostPage extends BasePage {

    private static final By TITLE_INPUT = By.cssSelector("input[name='title']");
    private static final By DESCRIPTION_INPUT = By.cssSelector("textarea[name='desc']");
    private static final By CONTENT_EDITOR = By.cssSelector("[contenteditable='true']");
    // Clicking AntD's own .ant-select-selector (the actual focusable trigger) opens the
    // dropdown far more reliably than clicking the broader wrapping .ant-select div -
    // a click on the wrapper can land on padding/whitespace and silently do nothing.
    private static final By CATEGORY_SELECT_TRIGGER = By.xpath(
            "//div[contains(@class,'ant-select') and .//span[contains(@class,'ant-select-selection-placeholder') "
                    + "and normalize-space()='Select a category']]//div[contains(@class,'ant-select-selector')]");
    private static final By CATEGORY_OPTION = By.cssSelector(
            ".ant-select-dropdown:not(.ant-select-dropdown-hidden) .ant-select-item-option");
    private static final By CREATE_POST_BUTTON = By.xpath("//button[normalize-space()='Create Post']");

    public WritePostPage(WebDriver driver) {
        super(driver);
    }

    public void enterTitle(String title) {
        find(TITLE_INPUT).sendKeys(title);
    }

    public void enterDescription(String description) {
        find(DESCRIPTION_INPUT).sendKeys(description);
    }

    public void enterContent(String content) {
        WebElement editor = find(CONTENT_EDITOR);
        editor.click();
        editor.sendKeys(content);
    }

    /**
     * Waits for at least one option to become visible rather than for ALL matches
     * of {@code CATEGORY_OPTION} to be visible simultaneously: AntD appears to keep
     * a stale/hidden copy of the option list in the DOM from a prior render, which
     * matches the same CSS selector but is never itself visible - so a strict
     * "every match must be visible" wait (confirmed live) can time out forever even
     * though the real, currently-open dropdown already has valid clickable options.
     */
    public void selectFirstAvailableCategory() {
        WebElement trigger = find(CATEGORY_SELECT_TRIGGER);
        trigger.click();

        new WaitUtils(driver, Duration.ofSeconds(10))
                .until(d -> d.findElements(CATEGORY_OPTION).stream().anyMatch(WebElement::isDisplayed));

        driver.findElements(CATEGORY_OPTION).stream()
                .filter(WebElement::isDisplayed)
                .findFirst()
                .orElseThrow()
                .click();
    }

    public void clickCreatePost() {
        click(CREATE_POST_BUTTON);
    }

    /**
     * Fills the minimum required fields, submits, waits for the redirect AND for the
     * new post's own title to actually render on the resulting page (the redirect
     * alone was observed live to occasionally fire before the underlying write had
     * actually settled), then returns the resulting public post URL.
     */
    public String createPost(String title, String description, String content) {
        enterTitle(title);
        enterDescription(description);
        enterContent(content);
        selectFirstAvailableCategory();
        clickCreatePost();
        wait.waitForUrlContains("/posts/");
        wait.until(d -> {
            Object bodyText = ((JavascriptExecutor) d).executeScript("return document.body.innerText || '';");
            return bodyText instanceof String && ((String) bodyText).contains(title);
        });
        return getCurrentUrl();
    }
}
