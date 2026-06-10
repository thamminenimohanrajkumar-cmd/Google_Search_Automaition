package com.selenium.miniproject;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.SkipException;
import org.testng.annotations.*;
import org.testng.asserts.SoftAssert;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Date;

public class GoogleSearch {

    private WebDriver driver;
    private WebDriverWait wait;
    private String currentBrowser;
    private SoftAssert softAssert = new SoftAssert();

    // SETUP
    @Parameters("browserType")
    @BeforeClass(alwaysRun = true)
    public void setUp(@Optional("chrome") String browserType) {
        this.currentBrowser = browserType.toLowerCase();
        try {
            switch (currentBrowser) {
                case "firefox":
                    FirefoxOptions firefoxOptions = new FirefoxOptions();
                    firefoxOptions.addPreference("dom.webnotifications.enabled", false);
                    driver = new FirefoxDriver(firefoxOptions);
                    break;

                case "edge":
                    EdgeOptions edgeOptions = new EdgeOptions();
                    edgeOptions.addArguments("--start-maximized", "--disable-notifications");
                    driver = new EdgeDriver(edgeOptions);
                    break;

                case "chrome":
                    ChromeOptions chromeOptions = new ChromeOptions();
                    chromeOptions.addArguments("--disable-blink-features=AutomationControlled");
                    chromeOptions.addArguments("--start-maximized");
                    chromeOptions.addArguments("--disable-notifications");
                    chromeOptions.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
                    chromeOptions.setExperimentalOption("useAutomationExtension", false);
                    driver = new ChromeDriver(chromeOptions);
                    break;

                default:
                    throw new RuntimeException("Unsupported browser: " + currentBrowser);

            }
        }
        catch (Exception e)
        {
            System.out.println(e.getMessage());
        }

        driver.manage().window().maximize();
        driver.manage().deleteAllCookies();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        driver.get("https://www.google.com");

        try {
            driver.findElement(By.id("L2AGLb")).click();
        } catch (Exception ignored) {}

        handleCaptchaIfPresent();
    }

    // Assert all after each test
    @AfterMethod(alwaysRun = true)
    public void assertAllSoftly()
    {
        softAssert.assertAll();
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    // TESTS

    @Test(priority = 1)
    public void testLinksCount() {
        int linkCount = driver.findElements(By.tagName("a")).size();
        System.out.println("[" + currentBrowser.toUpperCase() + "] Links count: " + linkCount);

        softAssert.assertTrue(linkCount > 0, "No links found on homepage");
    }

    @Test(priority = 2)
    public void testSearchAndSuggestions() {
        simulateHumanTyping("Cognizant");

        int suggestions = getSuggestionsCount();
        System.out.println("[" + currentBrowser.toUpperCase() + "] Suggestions: " + suggestions);

        softAssert.assertTrue(suggestions > 0, "No suggestions appeared");

        takeScreenshot("suggestions");
        submitSearch();
    }

    @Test(priority = 3)
    public void testAllTab() {
        navigateToTab("All");
        verifyTabIsActive("All");
        takeScreenshot("tab_all");
    }

    @Test(priority = 4)
    public void testImagesTab() {
        navigateToTab("Images");
        verifyTabIsActive("Images");
        takeScreenshot("tab_images");
    }

    @Test(priority = 5)
    public void testNewsTab() {
        navigateToTab("News");
        verifyTabIsActive("News");
        takeScreenshot("tab_news");
    }

    @Test(priority = 6)
    public void testVideosTab() {
        navigateToTab("Videos");
        verifyTabIsActive("Videos");
        takeScreenshot("tab_videos");
    }

    // ACTIONS

    private void simulateHumanTyping(String text) {
        WebElement input = driver.findElement(By.name("q"));
        for (char c : text.toCharArray()) {
            input.sendKeys(String.valueOf(c));
            try {
                Thread.sleep(200 + (int) (Math.random() * 200));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private int getSuggestionsCount() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//ul[@role='listbox']")));
        return driver.findElements(By.xpath("//li[@role='presentation']")).size();
    }

    private void submitSearch() {
        driver.findElement(By.name("q")).sendKeys(Keys.ENTER);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("search")));
    }

    private void navigateToTab(String tabName) {
        try {
            WebElement tab = wait.until(ExpectedConditions.elementToBeClickable(By.linkText(tabName)));
            tab.click();
        } catch (TimeoutException e) {
            WebElement tab = driver.findElement(By.xpath("//*[text()='" + tabName + "']"));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", tab);
        }
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("search")));
    }

    private void verifyTabIsActive(String expectedTabName) {
        try {
            By activeTabLocator = By.xpath("//*[@aria-current='page' or @selected]");
            WebElement activeTab = wait.until(ExpectedConditions.presenceOfElementLocated(activeTabLocator));

            String actualTabText = activeTab.getText();

            softAssert.assertTrue(actualTabText.contains(expectedTabName),
                    "Expected: " + expectedTabName + ", Found: " + actualTabText);

            System.out.println("[" + currentBrowser.toUpperCase() + "] Active tab: " + expectedTabName);

        } catch (Exception e) {
            softAssert.fail("Active tab not verified for: " + expectedTabName);
        }
    }

    // UTILITIES

    private void takeScreenshot(String baseName) {
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());

            File dest = new File("screenshots/" + currentBrowser + "_" + baseName + "_" + timestamp + ".png");

            dest.getParentFile().mkdirs();
            Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            System.err.println("Screenshot failed: " + e.getMessage());
        }
    }

    private void handleCaptchaIfPresent() {
        try {
            if (driver.getTitle().toLowerCase().contains("sorry")) {
                System.out.println(" CAPTCHA detected - solve manually");
                Thread.sleep(20000);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}