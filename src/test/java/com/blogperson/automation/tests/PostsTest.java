package com.blogperson.automation.tests;

import com.blogperson.automation.pages.HomePage;
import com.blogperson.automation.pages.PostsPage;
import com.blogperson.automation.tests.base.BaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.time.Duration;

@Epic("Blog Person")
@Feature("Posts listing, search and filter")
public class PostsTest extends BaseTest {

    private PostsPage openTrendingPosts() {
        getDriver().get(getBaseUrl() + "/en/posts?sort=trending");
        return new PostsPage(getDriver());
    }

    @Test(groups = {"regression"})
    @Severity(SeverityLevel.NORMAL)
    @Description("Search input is displayed with the expected placeholder text.")
    public void searchInputHasExpectedPlaceholder() {
        PostsPage posts = openTrendingPosts();

        Assert.assertTrue(posts.isSearchInputDisplayed(), "Search input should be visible");
        Assert.assertEquals(posts.getSearchInputPlaceholder(), "Search a post ...");
    }

    @DataProvider(name = "filterOptions")
    public Object[][] filterOptions() {
        return new Object[][]{{"Newest"}, {"Most Popular"}, {"Trending"}, {"Oldest"}};
    }

    @Test(groups = {"regression"}, dataProvider = "filterOptions")
    @Severity(SeverityLevel.NORMAL)
    @Description("Every documented filter option (Newest, Most Popular, Trending, Oldest) is present.")
    public void filterOptionIsDisplayed(String label) {
        PostsPage posts = openTrendingPosts();

        Assert.assertTrue(posts.isFilterOptionDisplayed(label), "Filter option not found: " + label);
    }

    @Test(groups = {"regression"})
    @Severity(SeverityLevel.MINOR)
    @Description("The 'All' category is displayed and links back to the unfiltered /posts route.")
    public void categoryAllIsDisplayed() {
        PostsPage posts = openTrendingPosts();

        Assert.assertTrue(posts.isCategoryAllDisplayed(), "Category 'All' should be displayed");
    }

    @Test(groups = {"regression", "responsive"})
    @Severity(SeverityLevel.MINOR)
    @Description("On a mobile-sized viewport the 'Filter or Search' toggle button is shown instead of the desktop sidebar.")
    public void mobileFilterOrSearchButtonVisibleOnSmallViewport() {
        getDriver().manage().window().setSize(new org.openqa.selenium.Dimension(390, 844));
        PostsPage posts = openTrendingPosts();

        Assert.assertTrue(posts.isMobileFilterOrSearchButtonDisplayed(),
                "'Filter or Search' button should be visible on mobile viewports");
    }

    @Test(groups = {"regression", "search"})
    @Severity(SeverityLevel.NORMAL)
    @Description("Typing a normal keyword into search does not crash the page.")
    public void searchWithKeywordDoesNotCrashPage() {
        PostsPage posts = openTrendingPosts();

        posts.typeInSearch("selenium");
        posts.waitForListToSettle(Duration.ofSeconds(20));

        Assert.assertTrue(posts.isLoaded(), "Heading should still be present after searching");
        Assert.assertTrue(posts.isNoUnexpectedBrowserAlertPresent(), "No unexpected browser alert should appear");
    }

    @Test(groups = {"regression", "search", "negative"})
    @Severity(SeverityLevel.NORMAL)
    @Description("Submitting an empty search string does not crash the page.")
    public void searchWithEmptyStringDoesNotCrashPage() {
        PostsPage posts = openTrendingPosts();

        posts.typeInSearch("");
        posts.waitForListToSettle(Duration.ofSeconds(20));

        Assert.assertTrue(posts.isLoaded(), "Heading should still be present after an empty search");
    }

    @Test(groups = {"regression", "search", "negative"})
    @Severity(SeverityLevel.NORMAL)
    @Description("Searching a keyword unlikely to match any post shows a graceful empty/no-crash state.")
    public void searchWithRandomValueDoesNotCrashPage() {
        PostsPage posts = openTrendingPosts();

        posts.typeInSearch("selenium_no_post_987654321");
        posts.waitForListToSettle(Duration.ofSeconds(20));

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertTrue(posts.isLoaded(), "Heading should still be present for a no-result search");
        softAssert.assertTrue(posts.isNoUnexpectedBrowserAlertPresent(), "No unexpected browser alert should appear");
        softAssert.assertAll();
    }

    @Test(groups = {"regression", "search", "negative"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("Special/HTML characters typed into search are treated as plain text input, not executed as script "
            + "(UI input-validation check only, no exploitation attempted).")
    public void searchWithSpecialCharactersIsHandledAsPlainText() {
        PostsPage posts = openTrendingPosts();
        String payload = "<script>alert(1)</script>";

        posts.typeInSearch(payload);

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(posts.getSearchInputValue(), payload,
                "Input value should reflect the literal text typed, not be stripped/altered unexpectedly");
        softAssert.assertTrue(posts.isNoUnexpectedBrowserAlertPresent(),
                "No browser alert should fire - input must never be executed as script");
        softAssert.assertTrue(posts.isLoaded(), "Page should remain functional after the input");
        softAssert.assertAll();
    }

    @Test(groups = {"regression"})
    @Severity(SeverityLevel.NORMAL)
    @Description("Navigating Home -> Trending -> Most Popular via the header keeps arriving at a valid Posts page.")
    public void navigatingBetweenSortOptionsKeepsPageValid() {
        openHomePage();
        HomePage home = new HomePage(getDriver());
        home.header.clickTrending();
        PostsPage posts = new PostsPage(getDriver());
        Assert.assertTrue(posts.isLoaded());

        posts.header.clickMostPopular();
        Assert.assertTrue(posts.getCurrentUrl().contains("sort=popular"));
        Assert.assertTrue(posts.isLoaded());
    }
}
