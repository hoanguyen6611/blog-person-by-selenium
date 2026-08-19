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

/**
 * EN <-> VI language switching. Vietnamese copy was confirmed by fetching
 * https://blog-person-fe.vercel.app/vi directly on 2026-08-18.
 */
@Epic("Blog Person")
@Feature("Localization")
public class LanguageTest extends BaseTest {

    @Test(groups = {"localization", "smoke", "regression"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("Switching from EN to VI changes the URL to /vi and translates the header + hero title.")
    public void switchEnglishToVietnamese() {
        openHomePage();
        HomePage home = new HomePage(getDriver());

        home.header.switchLanguage();

        Assert.assertTrue(home.getCurrentUrl().endsWith("/vi"), "URL should end with /vi after switching");
        Assert.assertEquals(home.getHeroTitle(), "Chuyển đổi ý tưởng thành tác động.");
        Assert.assertEquals(home.header.getNavLinkText("/posts?sort=trending"), "Xu hướng");
        Assert.assertEquals(home.header.getNavLinkText("/posts?sort=popular"), "Phổ biến nhất");
        Assert.assertEquals(home.header.getNavLinkText("/about"), "Giới thiệu");
        Assert.assertEquals(home.header.getNavLinkText("/cms/personal"), "Trang quản lý");
        Assert.assertEquals(home.header.getNavLinkText("/info"), "Thông tin");
    }

    @Test(groups = {"localization", "smoke", "regression"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("Switching from VI back to EN returns the URL to /en and restores the English hero title.")
    public void switchVietnameseToEnglish() {
        getDriver().get(getViUrl());
        HomePage home = new HomePage(getDriver());

        home.header.switchLanguage();

        Assert.assertTrue(home.getCurrentUrl().endsWith("/en"), "URL should end with /en after switching back");
        Assert.assertEquals(home.getHeroTitle(), "Transform ideas into impact.");
    }
}
