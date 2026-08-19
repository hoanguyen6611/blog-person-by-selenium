package com.blogperson.automation.tests;

import com.blogperson.automation.pages.AboutPage;
import com.blogperson.automation.pages.HomePage;
import com.blogperson.automation.tests.base.BaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * As of 2026-08-18 the About page body only renders a placeholder ("AboutPage").
 * These tests deliberately avoid asserting any specific copy - see AboutPage's
 * Javadoc - and instead verify the page loads, and that shared chrome
 * (header/footer) keeps working from it.
 */
@Epic("Blog Person")
@Feature("About page")
public class AboutTest extends BaseTest {

    private AboutPage openAbout() {
        getDriver().get(getBaseUrl() + "/en/about");
        return new AboutPage(getDriver());
    }

    @Test(groups = {"regression"})
    @Severity(SeverityLevel.NORMAL)
    @Description("About page loads at /en/about without a client-side crash.")
    public void aboutPageLoadsSuccessfully() {
        AboutPage about = openAbout();

        Assert.assertTrue(about.getCurrentUrl().endsWith("/en/about"));
        Assert.assertTrue(about.isMainContentDisplayed(), "Main content container should render");
    }

    @Test(groups = {"regression"})
    @Severity(SeverityLevel.MINOR)
    @Description("Footer is displayed on the About page.")
    public void footerIsDisplayedOnAboutPage() {
        AboutPage about = openAbout();

        Assert.assertTrue(about.footer.isDisplayed());
    }

    @Test(groups = {"navigation", "regression"})
    @Severity(SeverityLevel.MINOR)
    @Description("Header navigation still works from the About page.")
    public void headerNavigationStillWorksFromAbout() {
        AboutPage about = openAbout();

        about.header.clickHome();
        HomePage home = new HomePage(getDriver());

        Assert.assertTrue(home.getCurrentUrl().endsWith("/en"));
    }
}
