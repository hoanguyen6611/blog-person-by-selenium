package com.blogperson.automation.tests;

import com.blogperson.automation.pages.CmsPage;
import com.blogperson.automation.pages.HomePage;
import com.blogperson.automation.tests.base.BaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

/**
 * CMS area. Most tests here exercise the logged-out state (no test account
 * required). {@link #authenticatedUserSeesOwnCmsDashboard()} is the one
 * exception - it belongs to the "authenticated" group and only runs when
 * CMS test credentials are configured (see BaseTest#loginWithConfiguredCredentials).
 */
@Epic("Blog Person")
@Feature("CMS (unauthenticated)")
public class CmsTest extends BaseTest {

    private CmsPage openCms() {
        getDriver().get(getBaseUrl() + "/en/cms/personal");
        return new CmsPage(getDriver());
    }

    @Test(groups = {"smoke", "regression"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("CMS is reachable at /en/cms/personal and renders its shell for a logged-out visitor.")
    public void cmsPageLoadsForUnauthenticatedVisitor() {
        CmsPage cms = openCms();

        Assert.assertTrue(cms.getCurrentUrl().endsWith("/en/cms/personal"));
        Assert.assertTrue(cms.isSidebarHeadingDisplayed(), "'CMS Blog' sidebar heading should render");
    }

    @Test(groups = {"regression"})
    @Severity(SeverityLevel.NORMAL)
    @Description("All five CMS sidebar menu items are visible even without authentication.")
    public void cmsMenuItemsAreVisible() {
        CmsPage cms = openCms();

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertTrue(cms.isDashboardPersonalMenuItemDisplayed(), "Dashboard Personal missing");
        softAssert.assertTrue(cms.isMyPostsMenuItemDisplayed(), "My Posts missing");
        softAssert.assertTrue(cms.isMyPostsScheduleMenuItemDisplayed(), "My Posts Schedule missing");
        softAssert.assertTrue(cms.isSettingsMenuItemDisplayed(), "Settings missing");
        softAssert.assertTrue(cms.isSavePostMenuItemDisplayed(), "Save Post missing");
        softAssert.assertAll();
    }

    @Test(groups = {"smoke", "regression"})
    @Severity(SeverityLevel.BLOCKER)
    @Description("An unauthenticated visitor sees the 'You are not logged in' notice instead of personal CMS data.")
    public void unauthenticatedVisitorSeesNotLoggedInMessage() {
        CmsPage cms = openCms();

        Assert.assertTrue(cms.isNotLoggedInMessageDisplayed());
        Assert.assertEquals(cms.getNotLoggedInMessageText(), "You are not logged in");
    }

    @Test(groups = {"regression"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("Clicking 'My Posts' while unauthenticated does not expose another visitor's post-management data.")
    public void unauthenticatedVisitorCannotAccessMyPosts() {
        CmsPage cms = openCms();

        cms.clickMyPosts();

        Assert.assertTrue(cms.getCurrentUrl().contains("/cms/posts"), "URL should navigate to /cms/posts");
        Assert.assertTrue(cms.isNotLoggedInMessageDisplayed(),
                "'You are not logged in' should still gate the page content for an unauthenticated visitor");
    }

    @Test(groups = {"navigation", "regression"})
    @Severity(SeverityLevel.MINOR)
    @Description("Header navigation still works normally from within the CMS area.")
    public void headerNavigationStillWorksFromCms() {
        CmsPage cms = openCms();

        cms.header.clickHome();
        HomePage home = new HomePage(getDriver());

        Assert.assertTrue(home.getCurrentUrl().endsWith("/en"), "Home link should navigate back to /en");
    }

    @Test(groups = {"authenticated"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("A user who signs in via the custom Clerk login form (/en/login) sees their own "
            + "authenticated CMS dashboard (real stats) instead of the logged-out placeholder.")
    public void authenticatedUserSeesOwnCmsDashboard() {
        loginWithConfiguredCredentials();
        CmsPage cms = openCms();

        // Asserted in this order deliberately: on first paint after a full page load,
        // the CMS briefly renders its logged-out placeholder while Clerk's client-side
        // session check is still resolving (confirmed live on 2026-08-19), even though
        // a valid session cookie already exists. isAuthenticatedDashboardDisplayed()
        // waits for the real, positive signal (actual dashboard stats) instead of
        // asserting on the absence of that transient flash.
        Assert.assertTrue(cms.isAuthenticatedDashboardDisplayed(),
                "Authenticated personal dashboard stats ('Total posts') should render");
        Assert.assertFalse(cms.isNotLoggedInMessageDisplayedNow(),
                "'You are not logged in' should not still be showing once the dashboard has rendered");
    }
}
