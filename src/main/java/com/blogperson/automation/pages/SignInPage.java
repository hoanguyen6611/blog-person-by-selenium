package com.blogperson.automation.pages;

import com.blogperson.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Custom-styled Clerk sign-in form at /en/login, confirmed live on 2026-08-19:
 * a two-step flow - identifier ("Enter email or username") on the base /login
 * route, then a password step that Clerk itself navigates to at /login/factor-one.
 *
 * Locators use Clerk's own stable hooks rather than the site's localized/emoji
 * button labels ("Login ✋" etc., which are decorative and not guaranteed stable):
 * - #identifier-field / #password-field are Clerk's own field ids.
 * - .cl-formButtonPrimary is Clerk's primary-submit-button class, reused for
 *   whichever step is currently active (confirmed: exactly one match per step).
 */
public class SignInPage extends BasePage {

    private static final By IDENTIFIER_FIELD = By.id("identifier-field");
    private static final By PASSWORD_FIELD = By.id("password-field");
    private static final By PRIMARY_BUTTON = By.cssSelector(".cl-formButtonPrimary");

    public SignInPage(WebDriver driver) {
        super(driver);
    }

    public void enterIdentifier(String identifier) {
        type(IDENTIFIER_FIELD, identifier);
    }

    public void submitIdentifier() {
        click(PRIMARY_BUTTON);
    }

    public void enterPassword(String password) {
        type(PASSWORD_FIELD, password);
    }

    public void submitPassword() {
        click(PRIMARY_BUTTON);
    }

    /**
     * Full identifier -> password sign-in. Confirmed live on 2026-08-19 that Clerk's
     * post-password redirect is INCONSISTENT: sometimes it completes entirely on this
     * app's own domain, other times it briefly bounces through Clerk's own hosted
     * accounts.dev domain (where the session cookie actually gets set) before
     * redirecting back. So this waits in two steps instead of checking one fixed
     * signal: first that clicking submit actually changed something (proves the
     * click had an effect / surfaces a bad-credentials error via timeout), then that
     * the browser is no longer sitting on the intermediate accounts.dev hand-off page.
     */
    public void login(String identifier, String password) {
        find(IDENTIFIER_FIELD);
        enterIdentifier(identifier);
        submitIdentifier();
        find(PASSWORD_FIELD);
        String urlBeforeSubmit = driver.getCurrentUrl();
        enterPassword(password);
        submitPassword();
        wait.until(d -> !d.getCurrentUrl().equals(urlBeforeSubmit));
        wait.until(d -> !d.getCurrentUrl().contains("accounts.dev"));
    }
}
