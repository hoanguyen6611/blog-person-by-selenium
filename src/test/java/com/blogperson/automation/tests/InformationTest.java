package com.blogperson.automation.tests;

import com.blogperson.automation.pages.InformationPage;
import com.blogperson.automation.tests.base.BaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

@Epic("Blog Person")
@Feature("Information page")
public class InformationTest extends BaseTest {

    @Test(groups = {"regression"})
    @Severity(SeverityLevel.NORMAL)
    @Description("Career Objective, Projects, Work Experience, Education and Skills sections are all present "
            + "with non-empty content. Personal data itself is not asserted since it may change.")
    public void allInformationSectionsArePresentAndNonEmpty() {
        getDriver().get(getBaseUrl() + "/en/info");
        InformationPage info = new InformationPage(getDriver());

        SoftAssert softAssert = new SoftAssert();
        for (String heading : info.allSectionHeadings()) {
            softAssert.assertTrue(info.isSectionHeadingDisplayed(heading), "Missing section heading: " + heading);
            String content = info.getSectionContentText(heading);
            softAssert.assertFalse(content == null || content.isBlank(),
                    "Section '" + heading + "' should have non-empty content");
        }
        softAssert.assertAll();
    }
}
