package com.blogperson.automation.tests;

import com.blogperson.automation.pages.HomePage;
import com.blogperson.automation.tests.base.BaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.openqa.selenium.Dimension;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

@Epic("Blog Person")
@Feature("Responsive layout")
public class ResponsiveTest extends BaseTest {

    @DataProvider(name = "viewports")
    public Object[][] viewports() {
        return new Object[][]{
                {"Desktop", 1920, 1080},
                {"Tablet", 768, 1024},
                {"Mobile", 390, 844},
        };
    }

    @Test(groups = {"responsive", "regression"}, dataProvider = "viewports")
    @Severity(SeverityLevel.NORMAL)
    @Description("Home page renders the hero title and footer, and never overflows horizontally, "
            + "at desktop, tablet and mobile viewport sizes.")
    public void homePageRendersWithoutHorizontalOverflow(String device, int width, int height) {
        getDriver().manage().window().setSize(new Dimension(width, height));
        openHomePage();
        HomePage home = new HomePage(getDriver());

        Assert.assertEquals(home.getHeroTitle(), "Transform ideas into impact.",
                device + ": hero title should still render");
        Assert.assertTrue(home.footer.isDisplayed(), device + ": footer should still render");
        Assert.assertFalse(home.hasHorizontalOverflow(), device + ": page should not overflow horizontally");
    }

    @Test(groups = {"responsive", "smoke", "regression"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("On a mobile viewport the hamburger icon opens the slide-in navigation drawer.")
    public void mobileHamburgerMenuOpens() {
        getDriver().manage().window().setSize(new Dimension(390, 844));
        openHomePage();
        HomePage home = new HomePage(getDriver());

        Assert.assertFalse(home.header.isMobileMenuOpen(), "Drawer should start closed");

        home.header.openMobileMenu();

        Assert.assertTrue(home.header.isMobileMenuOpen(), "Drawer should be open after tapping the hamburger icon");
    }

    @Test(groups = {"responsive", "regression"})
    @Severity(SeverityLevel.NORMAL)
    @Description("A navigation item inside the open mobile drawer is clickable and navigates correctly.")
    public void mobileDrawerNavItemIsClickable() {
        getDriver().manage().window().setSize(new Dimension(390, 844));
        openHomePage();
        HomePage home = new HomePage(getDriver());

        home.header.openMobileMenu();
        home.header.clickMobileNavItem("/about");

        Assert.assertTrue(home.getCurrentUrl().endsWith("/en/about"),
                "Tapping 'About' in the mobile drawer should navigate to /en/about");
    }

    @Test(groups = {"responsive", "regression"})
    @Severity(SeverityLevel.MINOR)
    @Description("Posts page does not overflow horizontally on a mobile viewport.")
    public void postsPageRendersWithoutHorizontalOverflowOnMobile() {
        getDriver().manage().window().setSize(new Dimension(390, 844));
        getDriver().get(getBaseUrl() + "/en/posts?sort=trending");
        com.blogperson.automation.pages.PostsPage posts =
                new com.blogperson.automation.pages.PostsPage(getDriver());

        Assert.assertTrue(posts.isLoaded());
        Assert.assertFalse(posts.hasHorizontalOverflow(), "Posts page should not overflow horizontally on mobile");
    }
}
