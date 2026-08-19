package com.blogperson.automation.tests;

import com.blogperson.automation.pages.AboutPage;
import com.blogperson.automation.pages.CmsPage;
import com.blogperson.automation.pages.HomePage;
import com.blogperson.automation.pages.InformationPage;
import com.blogperson.automation.pages.NotFoundPage;
import com.blogperson.automation.pages.PostsPage;
import com.blogperson.automation.tests.base.BaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Blog Person")
@Feature("Header / navigation")
public class NavigationTest extends BaseTest {

    @Test(groups = {"navigation", "smoke", "regression"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("Trending link navigates to /posts?sort=trending and shows the Development Blog heading.")
    public void trendingNavigation() {
        openHomePage();
        HomePage home = new HomePage(getDriver());

        home.header.clickTrending();
        PostsPage posts = new PostsPage(getDriver());

        Assert.assertTrue(posts.getCurrentUrl().contains("/posts?sort=trending"),
                "URL should contain /posts?sort=trending");
        Assert.assertEquals(posts.getHeadingText(), "Development Blog");
    }

    @Test(groups = {"navigation", "smoke", "regression"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("Most Popular link navigates to /posts?sort=popular and shows the Development Blog heading.")
    public void mostPopularNavigation() {
        openHomePage();
        HomePage home = new HomePage(getDriver());

        home.header.clickMostPopular();
        PostsPage posts = new PostsPage(getDriver());

        Assert.assertTrue(posts.getCurrentUrl().contains("/posts?sort=popular"),
                "URL should contain /posts?sort=popular");
        Assert.assertEquals(posts.getHeadingText(), "Development Blog");
    }

    @Test(groups = {"navigation", "smoke", "regression"})
    @Severity(SeverityLevel.NORMAL)
    @Description("About link navigates to /about.")
    public void aboutNavigation() {
        openHomePage();
        HomePage home = new HomePage(getDriver());

        home.header.clickAbout();
        AboutPage about = new AboutPage(getDriver());

        Assert.assertTrue(about.getCurrentUrl().endsWith("/en/about"), "URL should end with /en/about");
        Assert.assertTrue(about.isMainContentDisplayed(), "Main content container should render");
    }

    @Test(groups = {"navigation", "smoke", "regression"})
    @Severity(SeverityLevel.NORMAL)
    @Description("Information link navigates to /info.")
    public void informationNavigation() {
        openHomePage();
        HomePage home = new HomePage(getDriver());

        home.header.clickInformation();
        InformationPage info = new InformationPage(getDriver());

        Assert.assertTrue(info.getCurrentUrl().endsWith("/en/info"), "URL should end with /en/info");
        Assert.assertTrue(info.isSectionHeadingDisplayed(InformationPage.CAREER_OBJECTIVE));
    }

    @Test(groups = {"navigation", "smoke", "regression"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("CMS link navigates to /cms/personal.")
    public void cmsNavigation() {
        openHomePage();
        HomePage home = new HomePage(getDriver());

        home.header.clickCms();
        CmsPage cms = new CmsPage(getDriver());

        Assert.assertTrue(cms.getCurrentUrl().endsWith("/en/cms/personal"), "URL should end with /en/cms/personal");
        Assert.assertTrue(cms.isSidebarHeadingDisplayed(), "CMS Blog sidebar heading should render");
    }

    @Test(groups = {"navigation", "regression"})
    @Severity(SeverityLevel.MINOR)
    @Description("Footer About link navigates to /about.")
    public void footerAboutLinkNavigation() {
        openHomePage();
        HomePage home = new HomePage(getDriver());

        home.footer.clickAbout();
        AboutPage about = new AboutPage(getDriver());

        Assert.assertTrue(about.getCurrentUrl().endsWith("/en/about"), "URL should end with /en/about");
    }

    @Test(groups = {"navigation", "regression"})
    @Severity(SeverityLevel.MINOR)
    @Description("Footer Privacy Policy link navigates without crashing the app.")
    public void footerPrivacyLinkNavigationDoesNotCrash() {
        openHomePage();
        HomePage home = new HomePage(getDriver());

        home.footer.clickPrivacyPolicy();

        Assert.assertTrue(home.getCurrentUrl().contains("/privacy"), "URL should contain /privacy");
        Assert.assertFalse(home.getTitle().isBlank(), "Page should still have rendered a title, not a blank crash page");
    }

    @Test(groups = {"navigation", "regression"})
    @Severity(SeverityLevel.NORMAL)
    @Description("Browser back/forward keeps navigation state consistent between Home and Trending.")
    public void browserBackAndForwardNavigation() {
        openHomePage();
        HomePage home = new HomePage(getDriver());
        home.header.clickTrending();
        PostsPage posts = new PostsPage(getDriver());
        Assert.assertTrue(posts.getCurrentUrl().contains("sort=trending"));

        posts.navigateBack();
        Assert.assertTrue(getDriver().getCurrentUrl().endsWith("/en"), "Back navigation should return to Home");

        posts.navigateForward();
        Assert.assertTrue(getDriver().getCurrentUrl().contains("sort=trending"),
                "Forward navigation should return to the Trending posts URL");
    }

    @Test(groups = {"navigation", "regression"})
    @Severity(SeverityLevel.NORMAL)
    @Description("Directly opening the Most Popular URL (deep link) renders the same page as navigating via the menu.")
    public void directUrlNavigationToMostPopular() {
        getDriver().get(getBaseUrl() + "/en/posts?sort=popular");
        PostsPage posts = new PostsPage(getDriver());

        Assert.assertTrue(posts.isLoaded(), "Development Blog heading should render on a direct deep link");
        Assert.assertTrue(posts.getCurrentUrl().contains("sort=popular"));
    }

    @Test(groups = {"navigation", "regression"})
    @Severity(SeverityLevel.MINOR)
    @Description("Refreshing the About page keeps the user on the same URL and re-renders successfully.")
    public void refreshingPageKeepsSameUrl() {
        getDriver().get(getBaseUrl() + "/en/about");
        AboutPage about = new AboutPage(getDriver());
        String urlBeforeRefresh = about.getCurrentUrl();

        about.refresh();

        Assert.assertEquals(about.getCurrentUrl(), urlBeforeRefresh, "URL should be unchanged after refresh");
        Assert.assertTrue(about.isMainContentDisplayed(), "Page should re-render after refresh");
    }

    @Test(groups = {"navigation", "regression", "negative"})
    @Severity(SeverityLevel.NORMAL)
    @Description("Navigating to a non-existing route renders the Next.js not-found page instead of crashing.")
    public void invalidRouteShowsNotFoundPage() {
        getDriver().get(getBaseUrl() + "/en/non-existing-page-automation-test");
        NotFoundPage notFound = new NotFoundPage(getDriver());

        Assert.assertTrue(notFound.isDisplayed(), "A 404 / not-found page should be rendered for an invalid route");
    }
}
