package com.blogperson.automation.pages.components;

import com.blogperson.automation.utils.ConfigReader;
import com.blogperson.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

/**
 * The header/navigation is shared by every page, so it is modelled once here
 * and composed into each Page Object instead of being duplicated.
 *
 * Locator notes (verified against the site's server-rendered HTML on 2026-08-18):
 * - Header links are real anchors with stable relative hrefs (/, /posts?sort=trending,
 *   /posts?sort=popular, /about, /cms/personal, /info) - preferred over visible text alone.
 * - The same links are duplicated verbatim inside a slide-in mobile drawer
 *   (a div toggled between the Tailwind classes "translate-x-full" / "translate-x-0").
 *   Both the desktop and mobile-drawer anchors share identical hrefs, so every lookup
 *   below resolves ALL matches and picks the one that is currently visible/displayed
 *   rather than relying on DOM order/index.
 * - "New Post" is an <button> (no href) rendered by AntD; its only stable handle is the
 *   visible text "New Post", so it is located via a text-based XPath (allowed per the
 *   locator priority list: visible text, no index-based path is used).
 * - Language switch is a plain <a href="/vi"> on English pages. The reverse direction
 *   (VI -> EN) is ASSUMED to be <a href="/en"> by symmetry; this was not independently
 *   confirmed against the VI page's raw HTML and should be revisited if it ever fails.
 * - All links are client-side (Next.js) route changes, not full page loads, so every
 *   click below explicitly waits for the resulting URL change instead of asserting on
 *   it immediately - a plain click() returns before the router has finished navigating.
 */
public class HeaderComponent {

    private final WebDriver driver;
    private final WaitUtils wait;

    private static final By HOME_LINK_WITHOUT_LOGO_IMAGE =
            By.xpath("//nav//a[@href='/'][not(.//img)]");
    private static final By HAMBURGER_ICON =
            By.xpath("//div[contains(@class,'md:hidden') and contains(@class,'cursor-pointer')]");
    private static final By MOBILE_DRAWER =
            By.xpath("//div[contains(@class,'fixed') and (contains(@class,'translate-x-full') or contains(@class,'translate-x-0'))]");
    private static final By NEW_POST_BUTTON =
            By.xpath("//nav//button[.//span[contains(normalize-space(.),'New Post')]]");
    private static final By ANY_DIALOG_OR_MODAL =
            By.cssSelector("[role='dialog'], .ant-modal, .cl-modalContent, .cl-component");
    private static final By ANY_TOAST_MESSAGE = By.cssSelector("section.Toastify > *");

    public HeaderComponent(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    private By navLink(String href) {
        return By.cssSelector("nav a[href='" + href + "']");
    }

    private WebElement firstVisible(By locator) {
        List<WebElement> elements = driver.findElements(locator);
        Optional<WebElement> visible = elements.stream().filter(WebElement::isDisplayed).findFirst();
        return visible.orElseThrow(() ->
                new NoSuchElementException("No visible element found for " + locator));
    }

    /** Clicks the element, then waits for the client-side router to actually change the URL. */
    private void clickAndWaitForUrlChange(WebElement element) {
        String urlBeforeClick = driver.getCurrentUrl();
        element.click();
        new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getDefaultTimeoutSeconds()))
                .until(d -> !d.getCurrentUrl().equals(urlBeforeClick));
    }

    public void clickHome() {
        wait.waitForVisible(HOME_LINK_WITHOUT_LOGO_IMAGE);
        clickAndWaitForUrlChange(firstVisible(HOME_LINK_WITHOUT_LOGO_IMAGE));
    }

    public void clickTrending() {
        wait.waitForVisible(navLink("/posts?sort=trending"));
        clickAndWaitForUrlChange(firstVisible(navLink("/posts?sort=trending")));
    }

    public void clickMostPopular() {
        wait.waitForVisible(navLink("/posts?sort=popular"));
        clickAndWaitForUrlChange(firstVisible(navLink("/posts?sort=popular")));
    }

    public void clickAbout() {
        wait.waitForVisible(navLink("/about"));
        clickAndWaitForUrlChange(firstVisible(navLink("/about")));
    }

    public void clickCms() {
        wait.waitForVisible(navLink("/cms/personal"));
        clickAndWaitForUrlChange(firstVisible(navLink("/cms/personal")));
    }

    public void clickInformation() {
        wait.waitForVisible(navLink("/info"));
        clickAndWaitForUrlChange(firstVisible(navLink("/info")));
    }

    public void clickNewPost() {
        wait.waitForVisible(NEW_POST_BUTTON);
        firstVisible(NEW_POST_BUTTON).click();
    }

    public boolean isNewPostButtonDisplayed() {
        return !driver.findElements(NEW_POST_BUTTON).isEmpty();
    }

    /**
     * What the "New Post" button visibly did. Its click handler is a client-side
     * AntD/Clerk interaction whose exact wiring (redirect vs. auth modal vs. toast)
     * could not be confirmed from static HTML, so this reports what was OBSERVED
     * rather than assuming one specific behaviour.
     */
    public enum NewPostOutcome {
        NAVIGATED, DIALOG_OR_MODAL_APPEARED, TOAST_APPEARED, NO_OBSERVABLE_CHANGE
    }

    public NewPostOutcome clickNewPostAndObserveOutcome() {
        String urlBeforeClick = driver.getCurrentUrl();
        clickNewPost();

        try {
            new WebDriverWait(driver, Duration.ofSeconds(8))
                    .until(d -> !d.getCurrentUrl().equals(urlBeforeClick)
                            || !d.findElements(ANY_DIALOG_OR_MODAL).isEmpty()
                            || !d.findElements(ANY_TOAST_MESSAGE).isEmpty());
        } catch (TimeoutException timeout) {
            return NewPostOutcome.NO_OBSERVABLE_CHANGE;
        }

        if (!driver.getCurrentUrl().equals(urlBeforeClick)) {
            return NewPostOutcome.NAVIGATED;
        }
        if (!driver.findElements(ANY_DIALOG_OR_MODAL).isEmpty()) {
            return NewPostOutcome.DIALOG_OR_MODAL_APPEARED;
        }
        return NewPostOutcome.TOAST_APPEARED;
    }

    /** Switches locale. Assumes an <a href="/vi"> on EN pages and <a href="/en"> on VI pages. */
    public void switchLanguage() {
        By enToVi = navLink("/vi");
        By viToEn = navLink("/en");
        if (!driver.findElements(enToVi).isEmpty()) {
            wait.waitForVisible(enToVi);
            clickAndWaitForUrlChange(firstVisible(enToVi));
        } else {
            wait.waitForVisible(viToEn);
            clickAndWaitForUrlChange(firstVisible(viToEn));
        }
    }

    /** Returns the visible text of the nav link with the given href, for either locale. */
    public String getNavLinkText(String href) {
        wait.waitForVisible(navLink(href));
        return firstVisible(navLink(href)).getText().trim();
    }

    public String getNewPostButtonText() {
        wait.waitForVisible(NEW_POST_BUTTON);
        return firstVisible(NEW_POST_BUTTON).getText().trim();
    }

    public boolean isLogoDisplayed() {
        return !driver.findElements(By.cssSelector("nav a[href='/'] img[alt='Logo']")).isEmpty();
    }

    public void openMobileMenu() {
        wait.waitForClickable(HAMBURGER_ICON).click();
        wait.until(d -> isMobileMenuOpen());
    }

    public boolean isMobileMenuOpen() {
        List<WebElement> drawers = driver.findElements(MOBILE_DRAWER);
        return !drawers.isEmpty() && drawers.get(0).getAttribute("class").contains("translate-x-0");
    }

    public void clickMobileNavItem(String href) {
        WebElement drawer = driver.findElement(MOBILE_DRAWER);
        WebElement link = drawer.findElement(By.cssSelector("a[href='" + href + "']"));
        wait.raw().until(d -> link.isDisplayed());
        clickAndWaitForUrlChange(link);
    }
}
