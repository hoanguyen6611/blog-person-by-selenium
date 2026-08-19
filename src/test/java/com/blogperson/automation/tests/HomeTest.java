package com.blogperson.automation.tests;

import com.blogperson.automation.pages.HomePage;
import com.blogperson.automation.tests.base.BaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Blog Person")
@Feature("Home page")
public class HomeTest extends BaseTest {

    @Test(groups = {"smoke", "regression"})
    @Severity(SeverityLevel.BLOCKER)
    @Description("Home page loads at /en with the correct URL, logo and hero title.")
    public void homePageLoadsSuccessfully() {
        openHomePage();
        HomePage home = new HomePage(getDriver());

        Assert.assertTrue(home.getCurrentUrl().endsWith("/en"), "URL should end with /en");
        Assert.assertTrue(home.header.isLogoDisplayed(), "Logo should be displayed in the header");
        Assert.assertEquals(home.getHeroTitle(), "Transform ideas into impact.",
                "Hero title text should match exactly");
    }

    @Test(groups = {"regression"})
    @Severity(SeverityLevel.NORMAL)
    @Description("Hero description and Start Writing CTA are visible and enabled.")
    public void heroSectionDisplaysDescriptionAndCta() {
        openHomePage();
        HomePage home = new HomePage(getDriver());

        String description = home.getHeroDescription();
        Assert.assertFalse(description.isBlank(), "Hero description should not be empty");
        Assert.assertTrue(home.isStartWritingButtonDisplayed(), "Start Writing CTA should be visible");
    }

    @Test(groups = {"regression"})
    @Severity(SeverityLevel.NORMAL)
    @Description("Explore Categories, Featured Posts and Recent Posts sections are all present.")
    public void mainSectionsAreDisplayed() {
        openHomePage();
        HomePage home = new HomePage(getDriver());

        Assert.assertTrue(home.isExploreCategoriesDisplayed(), "Explore Categories section missing");
        Assert.assertTrue(home.isFeaturedPostsDisplayed(), "Featured Posts section missing");
        Assert.assertTrue(home.isRecentPostsDisplayed(), "Recent Posts section missing");
    }

    @Test(groups = {"smoke", "regression"})
    @Severity(SeverityLevel.NORMAL)
    @Description("Footer is rendered on the Home page.")
    public void footerIsDisplayed() {
        openHomePage();
        HomePage home = new HomePage(getDriver());

        Assert.assertTrue(home.footer.isDisplayed(), "Footer should be displayed");
    }

    @Test(groups = {"regression"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("Clicking Start Writing navigates to the /write editor route.")
    public void startWritingNavigatesToWriteRoute() {
        openHomePage();
        HomePage home = new HomePage(getDriver());

        home.clickStartWriting();

        Assert.assertTrue(home.getCurrentUrl().contains("/write"),
                "URL should navigate to the /write route after clicking Start Writing");
    }
}
