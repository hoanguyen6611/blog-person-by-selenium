package com.blogperson.automation.pages;

import com.blogperson.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/**
 * Authenticated CMS post management table (/en/cms/posts), confirmed live on
 * 2026-08-19. Verified behaviour worth calling out:
 * - The table sorts oldest-first, so a just-created post is always on the
 *   LAST pagination page, never the first - {@link #deletePostByTitle(String)}
 *   jumps straight there instead of paging through everything.
 * - A freshly created post can take roughly a MINUTE to appear here at all,
 *   even though its own public detail page renders immediately (measured live:
 *   up to ~63s in one run) - almost certainly a backend/CDN cache on this list
 *   endpoint specifically. deletePostByTitle() retries over a realistic window
 *   to account for this rather than failing fast.
 * - Each row's Action cell has an edit and a delete icon button, matched by
 *   AntD's own `aria-label` ("edit"/"delete") rather than by icon SVG shape.
 * - Clicking delete opens an AntD confirm Modal ("Delete post" / "Are you sure
 *   you want to Delete post?"); this must click that modal's "OK" button
 *   before the row is actually removed. Deletion is then verified via
 *   staleness of the captured row element, which is correct regardless of
 *   how the table re-paginates afterwards.
 * - The delete button can sit underneath the page's sticky header once the
 *   table scrolls, which a plain click() then reports as intercepted - so
 *   this scrolls it into view (centered) before clicking.
 */
public class CmsPostsPage extends BasePage {

    private static final By TABLE = By.cssSelector("table");
    private static final By PAGINATION_ITEMS = By.xpath("//li[contains(@class,'ant-pagination-item')]");
    private static final By DELETE_CONFIRM_OK_BUTTON = By.xpath(
            "//div[contains(@class,'ant-modal-footer')]//button[.//span[normalize-space()='OK']]");

    public CmsPostsPage(WebDriver driver) {
        super(driver);
    }

    public void waitForTableLoaded() {
        find(TABLE);
    }

    private By titleCell(String title) {
        return By.xpath("//td[normalize-space()='" + title + "']");
    }

    public boolean isPostVisibleOnCurrentPage(String title) {
        return !driver.findElements(titleCell(title)).isEmpty();
    }

    public void goToLastPage() {
        wait.waitForVisible(PAGINATION_ITEMS);
        List<WebElement> pages = driver.findElements(PAGINATION_ITEMS);
        if (!pages.isEmpty()) {
            pages.get(pages.size() - 1).click();
            wait.waitForVisible(TABLE);
        }
    }

    /**
     * Finds the row for the given exact post title and clicks its delete icon.
     * Retries over roughly two minutes (reloading and re-checking every 10s) to
     * absorb the list's own cache lag - see class Javadoc. Thread.sleep is used
     * deliberately: there is no DOM-observable signal for this kind of external
     * backend eventual consistency.
     */
    public void deletePostByTitle(String title) {
        WebElement titleCellElement = null;
        for (int attempt = 1; attempt <= 12 && titleCellElement == null; attempt++) {
            if (attempt > 1) {
                try {
                    Thread.sleep(10_000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                open(driver.getCurrentUrl());
            }
            waitForTableLoaded();
            goToLastPage();
            List<WebElement> matches = driver.findElements(titleCell(title));
            if (!matches.isEmpty() && matches.get(0).isDisplayed()) {
                titleCellElement = matches.get(0);
            }
        }
        if (titleCellElement == null) {
            titleCellElement = wait.waitForVisible(titleCell(title));
        }

        WebElement row = titleCellElement.findElement(By.xpath("./ancestor::tr"));
        WebElement deleteButton = row.findElement(By.xpath(".//button[.//span[@aria-label='delete']]"));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center'});", deleteButton);
        deleteButton.click();
        click(DELETE_CONFIRM_OK_BUTTON);
        wait.until(ExpectedConditions.stalenessOf(row));
    }
}
