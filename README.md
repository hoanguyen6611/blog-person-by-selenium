# Blog Person - Selenium UI Automation

Web UI automation test suite for **https://blog-person-fe.vercel.app** (EN/VI),
built with Java 17, Selenium WebDriver, TestNG, Maven, WebDriverManager, the
Page Object Model, Allure reporting and Log4j2/SLF4J logging.

## Prerequisites

- Java 17+ (`java -version`)
- Maven 3.9+ (`mvn -version`)
- Google Chrome and/or Mozilla Firefox installed locally
  (driver binaries are downloaded automatically by WebDriverManager - no manual
  chromedriver/geckodriver setup needed)

## Project structure

```
src/main/java/com/blogperson/automation
├── base/BasePage.java                  # shared find/click/type/wait helpers
├── driver/DriverFactory.java           # ThreadLocal<WebDriver> factory (Chrome/Firefox)
├── pages/                              # Page Objects (Home, Posts, About, Information, CMS, NotFound)
│   └── components/                     # Header & Footer, composed into every page
└── utils/                              # ConfigReader, WaitUtils, ScreenshotUtils

src/test/java/com/blogperson/automation/tests
├── base/BaseTest.java                  # driver lifecycle (@BeforeMethod/@AfterMethod)
├── listeners/TestListener.java         # screenshot-on-failure + Allure attachment
└── *.java                              # test classes, one per feature area

src/test/resources/
├── config.properties                   # baseUrl, language, browser, headless, timeouts
└── log4j2.xml

testng.xml                              # suite definition (all groups)
.github/workflows/selenium-tests.yml    # CI: Chrome headless on push/PR/dispatch
```

## Running the tests

```bash
# Everything, default browser (Chrome), headed
mvn clean test

# Explicit browser
mvn clean test -Dbrowser=chrome
mvn clean test -Dbrowser=firefox

# Headless (recommended for CI)
mvn clean test -Dheadless=true

# Only the smoke suite
mvn clean test -Dgroups=smoke

# Regression, excluding anything that needs a logged-in session
mvn clean test -Dgroups=regression -DexcludedGroups=authenticated

# Combine flags freely
mvn clean test -Dbrowser=firefox -Dheadless=true -Dgroups=smoke,navigation
```

All of `browser`, `headless`, `groups` and `excludedGroups` are plain Maven
properties (see `pom.xml`) - any of them can be overridden from the CLI,
and `browser`/`headless` are also honoured by `ConfigReader` if you want to
set them once in `src/test/resources/config.properties` instead.

### Running the `authenticated` group

Two tests sign in via the app's own /en/login form and need a real CMS
account: `CmsTest.authenticatedUserSeesOwnCmsDashboard` (read-only) and
`NewPostTest.authenticatedUserCanCreateAndPublishAPost` (creates a real,
uniquely-titled post via the /write editor, then always deletes it again -
see the method Javadoc). Provide credentials via system properties or
environment variables - **never** commit them to `config.properties`:

```bash
mvn clean test -Dgroups=authenticated -Dcms.username=<user> -Dcms.password=<pass>
# or
CMS_USERNAME=<user> CMS_PASSWORD=<pass> mvn clean test -Dgroups=authenticated
```

Without credentials configured, both tests skip cleanly (they do not fail).
The create/delete test typically takes 60-90s because of a confirmed
CDN/backend cache delay on the CMS posts list - see "Known issues" below.

### Screenshots

A screenshot is always captured on failure, saved to `target/screenshots/`
and attached to the Allure report (see `TestListener`). To also get one for
every *passing* test - a full visual record of a run, at the cost of one
extra screenshot per test - turn it on with:

```bash
mvn clean test -Dscreenshot.onPass=true
```

(or set `screenshot.onPass=true` in `src/test/resources/config.properties`
to make it the default). File names are suffixed `_pass` / `_failure` so
both kinds can live in the same directory without colliding.

## TestNG groups

| Group           | Meaning                                                        |
|-----------------|------------------------------------------------------------------|
| `smoke`         | Minimal "is the app alive" set - see list below                 |
| `regression`    | Full functional coverage                                        |
| `navigation`    | Header/footer/deep-link/back-forward navigation                 |
| `search`        | Posts search box behaviour                                      |
| `localization`  | EN ↔ VI language switching                                      |
| `responsive`    | Desktop/tablet/mobile viewport + hamburger menu                 |
| `negative`      | Empty/invalid/special-character search, invalid routes          |
| `authenticated` | Requires a logged-in CMS session - skips cleanly without credentials; **excluded by default in CI** |

A test can (and often does) belong to more than one group.

### Smoke suite

1. Home page loads (`HomeTest.homePageLoadsSuccessfully`)
2. Trending navigation (`NavigationTest.trendingNavigation`)
3. Most Popular navigation (`NavigationTest.mostPopularNavigation`)
4. About navigation (`NavigationTest.aboutNavigation`)
5. Information navigation (`NavigationTest.informationNavigation`)
6. EN → VI (`LanguageTest.switchEnglishToVietnamese`)
7. VI → EN (`LanguageTest.switchVietnameseToEnglish`)
8. CMS unauthenticated state (`CmsTest.cmsPageLoadsForUnauthenticatedVisitor`,
   `CmsTest.unauthenticatedVisitorSeesNotLoggedInMessage`)
9. New Post button presence (`NewPostTest.newPostButtonIsVisibleInHeader`)

## Allure report

```bash
mvn clean test
allure serve target/allure-results
```

(Requires the [Allure CLI](https://allurereport.org/docs/gettingstarted-installation/)
on your PATH; `allure serve` builds and opens a temporary local report.)

## CI (GitHub Actions)

`.github/workflows/selenium-tests.yml` runs on every push/PR to `main` and can
also be triggered manually (`workflow_dispatch`, with optional `groups` /
`excludedGroups` inputs). It runs headless Chrome, then uploads Surefire
reports, failure screenshots and Allure results as build artifacts.

## Known issues found by this suite

- **`ResponsiveTest.homePageRendersWithoutHorizontalOverflow[Tablet, 768, 1024]`
  fails against the live site as of 2026-08-18** and is left failing on purpose
  rather than weakened, because it has caught a real layout bug: at a 768px-wide
  viewport the Home page's `document.documentElement.scrollWidth` measures 842px
  against a 768px `clientWidth` (confirmed via direct JS measurement, not just
  the WebDriver check), i.e. roughly 74px of unwanted horizontal overflow/scroll.
  Desktop (1920x1080) and mobile (390x844) do not exhibit this. Worth filing as
  a bug against the site itself; until fixed, expect this one test to be red.
- **The CMS posts list (`/cms/posts`) lags well behind reality.** A freshly
  created post's own public detail page renders immediately, but the same post
  took as long as ~63 seconds (measured directly, several times) to appear in
  the admin "My Posts" table - almost certainly a CDN/backend cache on that
  specific list endpoint. `CmsPostsPage.deletePostByTitle` retries over a ~2
  minute window to work around this, which is why the authenticated create/delete
  test is slow rather than a design choice.
- **Not a site bug, but worth recording:** the category dropdown's option list
  looked like it "never opened" under `ExpectedConditions.visibilityOfAllElementsLocatedBy`
  even though the same options were reliably present and clickable via a plain
  `findElements()` check. Root cause: AntD appears to keep a stale/hidden copy of
  the option list in the DOM, which matches the same CSS selector but is never
  itself visible - so the strict "every match must be visible" condition can
  never be satisfied. `WritePostPage.selectFirstAvailableCategory()` now waits
  for *any* match to be visible instead.

## Test coverage

- **Home**: load/URL, logo, hero title/description, Start Writing CTA,
  Explore Categories / Featured Posts / Recent Posts sections, footer.
- **Navigation**: Home/Trending/Most Popular/About/CMS/Information links,
  footer links, browser back/forward, deep links, page refresh, invalid route (404).
- **Posts (Trending & Most Popular)**: heading, search input + placeholder,
  filter checkboxes (Newest/Most Popular/Trending/Oldest), category "All",
  mobile "Filter or Search" toggle, normal/empty/no-result/special-character search.
- **Language**: EN → VI and VI → EN, header text + hero title translation.
- **About**: loads without crashing, footer, header still functional
  (content itself is a known placeholder - see Known limitations).
- **Information**: all five resume sections present with non-empty content
  (personal data itself is never asserted).
- **CMS (unauthenticated)**: URL, sidebar heading, all 5 menu items visible,
  "You are not logged in" notice, no protected data leaks when clicking a
  sidebar item while logged out.
- **CMS (authenticated, `authenticated` group)**: signing in via the real
  /en/login form grants access to the personal dashboard (real stats replace
  the logged-out placeholder).
- **New Post / Start Writing**: button visibility, outcome of clicking New Post
  observed flexibly (navigation vs. modal vs. toast - see Known limitations).
- **New Post creation (authenticated, `authenticated` group)**: a signed-in
  user can fill in and submit the /write editor, and the resulting post really
  renders on its public detail page; the post is then deleted again via the
  CMS "My Posts" table so no permanent content is left behind.
- **Responsive**: 1920x1080 / 768x1024 / 390x844, no horizontal overflow,
  mobile hamburger menu open + a drawer nav item is clickable.

## Known limitations / not automated

- **Editing an existing post, scheduling, Settings, Users/Categories/Tags
  management, and Save Post** are not automated - only creating a post (and
  deleting it again) and viewing the personal dashboard are covered under the
  `authenticated` group. These would follow the same login pattern
  (`BaseTest.loginWithConfiguredCredentials()`) if extended.
- **"New Post" button exact behaviour** is unconfirmed: it is a plain AntD
  `<button>` with no `href`, so its client-side handler (redirect vs. Clerk
  modal vs. toast) could not be determined from static HTML. The test verifies
  *some* observable outcome occurs (see `HeaderComponent.clickNewPostAndObserveOutcome`)
  rather than asserting one specific behaviour.
- **VI → EN language link** (`<a href="/en">` on the Vietnamese page) is assumed
  by symmetry with the confirmed `<a href="/vi">` on the English page; it was
  not independently confirmed against the VI page's raw HTML.
- **About page content** is a placeholder (`AboutPage` literal text) at the time
  this suite was written, so no specific copy is asserted - only that the page
  loads and shared chrome keeps working.
- **Exact Posts card markup** (once real blog posts load) could not be inspected
  because the list is fetched client-side and only a "Loading..." placeholder was
  observed server-side. Post *count* is never asserted (API-driven, can legitimately
  change); search/filter tests assert "the page stayed usable and the heading is
  still there", not exact result content.

## Suggested next steps

- Extend the `authenticated` group to editing an existing post, scheduling,
  and Settings, following the same login + Page Object pattern.
- If the CMS posts list's ~60s cache lag is fixable server-side (e.g. shortening
  an ISR revalidate window or invalidating on write), do that - it would let
  `CmsPostsPage.deletePostByTitle` use a much shorter timeout.
- If the site adds `data-testid` attributes, migrate the highest-churn-risk
  locators (search input, filter checkboxes, New Post button) to them first.
- Add a visual snapshot of the mobile drawer's open/closed CSS transform once
  it can be confirmed with a live browser session, to tighten
  `HeaderComponent.isMobileMenuOpen()` beyond the current class-name check.
- Wire the Allure report upload into a GitHub Pages deploy step for
  browsable historical trend reports instead of just artifact zips.
