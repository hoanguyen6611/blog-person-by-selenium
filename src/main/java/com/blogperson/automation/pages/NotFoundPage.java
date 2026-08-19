package com.blogperson.automation.pages;

import com.blogperson.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Next.js default not-found page, confirmed via a direct HTTP request to
 * an invalid route returning a real HTTP 404 with title
 * "404: This page could not be found." and matching on-page h1/h2 text.
 */
public class NotFoundPage extends BasePage {

    private static final By NOT_FOUND_CODE = By.xpath("//h1[normalize-space()='404']");
    private static final By NOT_FOUND_MESSAGE =
            By.xpath("//h2[normalize-space()='This page could not be found.']");

    public NotFoundPage(WebDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return isDisplayed(NOT_FOUND_CODE) && isDisplayed(NOT_FOUND_MESSAGE);
    }
}
