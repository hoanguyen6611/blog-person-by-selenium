package com.blogperson.automation.pages;

import com.blogperson.automation.base.BasePage;
import com.blogperson.automation.pages.components.FooterComponent;
import com.blogperson.automation.pages.components.HeaderComponent;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

/**
 * Information page (/en/info): a static resume/profile page.
 * Section headings are real <h2> elements with exact text, each immediately
 * followed by a sibling container holding the section's content - verified
 * against the server-rendered HTML on 2026-08-18.
 *
 * Personal data (name, dates, employers, etc.) is intentionally never asserted;
 * only the presence and non-emptiness of each section is checked, per the task's
 * instruction to avoid hard-coding content that belongs to a real person's profile.
 */
public class InformationPage extends BasePage {

    public final HeaderComponent header;
    public final FooterComponent footer;

    public static final String CAREER_OBJECTIVE = "Career Objective";
    public static final String PROJECTS = "Projects";
    public static final String WORK_EXPERIENCE = "Work Experience";
    public static final String EDUCATION = "Education";
    public static final String SKILLS = "Skills";

    public InformationPage(WebDriver driver) {
        super(driver);
        this.header = new HeaderComponent(driver);
        this.footer = new FooterComponent(driver);
    }

    private By sectionHeading(String heading) {
        return By.xpath("//h2[normalize-space()='" + heading + "']");
    }

    private By sectionContent(String heading) {
        return By.xpath("//h2[normalize-space()='" + heading + "']/following-sibling::*[1]");
    }

    public boolean isSectionHeadingDisplayed(String heading) {
        return isDisplayed(sectionHeading(heading));
    }

    public String getSectionContentText(String heading) {
        return textOf(sectionContent(heading));
    }

    public List<String> allSectionHeadings() {
        return List.of(CAREER_OBJECTIVE, PROJECTS, WORK_EXPERIENCE, EDUCATION, SKILLS);
    }
}
