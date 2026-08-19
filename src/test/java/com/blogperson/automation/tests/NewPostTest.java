package com.blogperson.automation.tests;

import com.blogperson.automation.pages.CmsPostsPage;
import com.blogperson.automation.pages.HomePage;
import com.blogperson.automation.pages.WritePostPage;
import com.blogperson.automation.pages.components.HeaderComponent;
import com.blogperson.automation.tests.base.BaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * "New Post" (header button) and "Start Writing" (hero CTA, covered in HomeTest)
 * are the app's two entry points into content creation.
 *
 * Unauthenticated behaviour is verified with a flexible, outcome-observing check
 * (see HeaderComponent#clickNewPostAndObserveOutcome) instead of assuming one
 * specific redirect/modal/toast implementation.
 *
 * {@link #authenticatedUserCanCreateAndPublishAPost()} requires a real, signed-in
 * session and is tagged group "authenticated" - it is skipped (via
 * BaseTest#loginWithConfiguredCredentials) unless CMS test credentials are
 * configured, so a default CI run without secrets stays green. Because it
 * creates a REAL, publicly visible post on this production blog, it always
 * deletes that same post again in a finally block - see the method Javadoc.
 */
@Epic("Blog Person")
@Feature("New Post / Start Writing")
public class NewPostTest extends BaseTest {

    @Test(groups = {"smoke", "regression"})
    @Severity(SeverityLevel.NORMAL)
    @Description("The 'New Post' button is visible in the header for an unauthenticated visitor.")
    public void newPostButtonIsVisibleInHeader() {
        openHomePage();
        HomePage home = new HomePage(getDriver());

        Assert.assertTrue(home.header.isNewPostButtonDisplayed(), "'New Post' button should be visible");
    }

    @Test(groups = {"regression"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("Clicking 'New Post' produces an observable, non-broken result: a navigation, an auth "
            + "modal/dialog, or a toast notification - whichever this deployment currently implements.")
    public void clickingNewPostProducesAnObservableOutcome() {
        openHomePage();
        HomePage home = new HomePage(getDriver());

        HeaderComponent.NewPostOutcome outcome = home.header.clickNewPostAndObserveOutcome();

        Assert.assertNotEquals(outcome, HeaderComponent.NewPostOutcome.NO_OBSERVABLE_CHANGE,
                "Clicking 'New Post' should produce a visible navigation, dialog or toast - "
                        + "seeing none suggests the button is broken");
    }

    /**
     * End-to-end: log in, fill the /write editor's required fields (title,
     * description, body, category), submit, and confirm the app redirects to the
     * new post's public detail page. The title is timestamped to guarantee
     * uniqueness across runs. However this run finishes, the finally block
     * deletes that exact post via the CMS "My Posts" table (CmsPostsPage,
     * which also confirms the delete via its modal) - so this test never
     * leaves permanent content on the production blog, even on assertion failure.
     */
    @Test(groups = {"authenticated"})
    @Severity(SeverityLevel.NORMAL)
    @Description("A signed-in user can create and publish a post via the /write editor; the test post "
            + "is always deleted again afterwards so no permanent content is left on the production blog.")
    public void authenticatedUserCanCreateAndPublishAPost() {
        loginWithConfiguredCredentials();

        String uniqueTitle = "Selenium Automation Test Post " + System.currentTimeMillis();
        getDriver().get(getBaseUrl() + "/en/write");
        WritePostPage writePost = new WritePostPage(getDriver());

        try {
            String resultingUrl = writePost.createPost(
                    uniqueTitle,
                    "Temporary post created by an automated Selenium test run; auto-deleted afterwards.",
                    "This is temporary automated test content and is safe to delete.");

            Assert.assertTrue(resultingUrl.contains("/posts/"),
                    "Creating a post should redirect to its public detail page");
        } finally {
            getDriver().get(getBaseUrl() + "/en/cms/posts");
            new CmsPostsPage(getDriver()).deletePostByTitle(uniqueTitle);
        }
    }
}
