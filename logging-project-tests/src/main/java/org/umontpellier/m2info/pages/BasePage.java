package org.umontpellier.m2info.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;

/**
 * Base Page Object - Contains common methods for all page objects
 * Implements Page Object Model pattern with reusable utilities
 */
public abstract class BasePage {

    protected WebDriver driver;
    protected WebDriverWait wait;
    protected static final Logger logger = LoggerFactory.getLogger(BasePage.class);

    // Common timeouts
    protected static final int DEFAULT_TIMEOUT = 20;
    protected static final int SHORT_TIMEOUT = 5;
    protected static final int LONG_TIMEOUT = 30;

    /**
     * Constructor
     *
     * @param driver WebDriver instance
     */
    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT));
    }

    /**
     * Wait for element to be visible
     *
     * @param locator element locator
     * @return visible WebElement
     */
    protected WebElement waitForVisibility(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Wait for element to be clickable
     *
     * @param locator element locator
     * @return clickable WebElement
     */
    protected WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Wait for element to be present in DOM
     *
     * @param locator element locator
     * @return present WebElement
     */
    protected WebElement waitForPresence(By locator) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    /**
     * Wait for all elements matching locator
     *
     * @param locator elements locator
     * @return list of WebElements
     */
    protected List<WebElement> waitForAllElements(By locator) {
        return wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
    }

    /**
     * Wait for element to disappear
     *
     * @param locator element locator
     */
    protected void waitForInvisibility(By locator) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /**
     * Click element with wait
     *
     * @param locator element locator
     */
    protected void click(By locator) {
        try {
            waitForClickable(locator).click();
            logger.debug("Clicked element: {}", locator);
        } catch (ElementClickInterceptedException e) {
            logger.warn("Click intercepted, trying JavaScript click");
            clickWithJavaScript(locator);
        }
    }

    /**
     * Click using JavaScript executor
     *
     * @param locator element locator
     */
    protected void clickWithJavaScript(By locator) {
        WebElement element = waitForPresence(locator);
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].click();", element);
        logger.debug("Clicked element with JavaScript: {}", locator);
    }

    /**
     * Type text into element
     *
     * @param locator element locator
     * @param text text to type
     */
    protected void type(By locator, String text) {
        WebElement element = waitForVisibility(locator);
        element.clear();
        element.sendKeys(text);
        logger.debug("Typed '{}' into element: {}", text, locator);
    }

    /**
     * Get text from element
     *
     * @param locator element locator
     * @return element text
     */
    protected String getText(By locator) {
        String text = waitForVisibility(locator).getText();
        logger.debug("Got text '{}' from element: {}", text, locator);
        return text;
    }

    /**
     * Get attribute value from element
     *
     * @param locator element locator
     * @param attribute attribute name
     * @return attribute value
     */
    protected String getAttribute(By locator, String attribute) {
        return waitForPresence(locator).getAttribute(attribute);
    }

    /**
     * Check if element is displayed
     *
     * @param locator element locator
     * @return true if element is displayed
     */
    protected boolean isDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    /**
     * Check if element exists in DOM
     *
     * @param locator element locator
     * @return true if element exists
     */
    protected boolean elementExists(By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    /**
     * Get count of elements matching locator
     *
     * @param locator elements locator
     * @return count of elements
     */
    protected int getElementCount(By locator) {
        return driver.findElements(locator).size();
    }

    /**
     * Wait for page to load completely
     */
    protected void waitForPageLoad() {
        wait.until(driver -> ((JavascriptExecutor) driver)
                .executeScript("return document.readyState").equals("complete"));
        logger.debug("Page loaded completely");
    }

    /**
     * Scroll to element
     *
     * @param locator element locator
     */
    protected void scrollToElement(By locator) {
        WebElement element = waitForPresence(locator);
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView(true);", element);
        logger.debug("Scrolled to element: {}", locator);
    }

    /**
     * Scroll to top of page
     */
    protected void scrollToTop() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("window.scrollTo(0, 0);");
    }

    /**
     * Scroll to bottom of page
     */
    protected void scrollToBottom() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("window.scrollTo(0, document.body.scrollHeight);");
    }

    /**
     * Accept browser alert
     */
    protected void acceptAlert() {
        wait.until(ExpectedConditions.alertIsPresent());
        driver.switchTo().alert().accept();
        logger.debug("Alert accepted");
    }

    /**
     * Dismiss browser alert
     */
    protected void dismissAlert() {
        wait.until(ExpectedConditions.alertIsPresent());
        driver.switchTo().alert().dismiss();
        logger.debug("Alert dismissed");
    }

    /**
     * Get alert text
     *
     * @return alert text
     */
    protected String getAlertText() {
        wait.until(ExpectedConditions.alertIsPresent());
        return driver.switchTo().alert().getText();
    }

    /**
     * Take screenshot as bytes
     *
     * @return screenshot as byte array
     */
    protected byte[] takeScreenshot() {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }

    /**
     * Get current page URL
     *
     * @return current URL
     */
    protected String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /**
     * Get page title
     *
     * @return page title
     */
    protected String getPageTitle() {
        return driver.getTitle();
    }

    /**
     * Refresh current page
     */
    protected void refreshPage() {
        driver.navigate().refresh();
        waitForPageLoad();
        logger.debug("Page refreshed");
    }

    /**
     * Navigate back
     */
    protected void navigateBack() {
        driver.navigate().back();
        waitForPageLoad();
    }

    /**
     * Navigate forward
     */
    protected void navigateForward() {
        driver.navigate().forward();
        waitForPageLoad();
    }

    /**
     * Execute JavaScript
     *
     * @param script JavaScript code
     * @param args script arguments
     * @return script result
     */
    protected Object executeScript(String script, Object... args) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        return js.executeScript(script, args);
    }

    /**
     * Wait with custom condition
     *
     * @param seconds timeout in seconds
     * @return WebDriverWait instance
     */
    protected WebDriverWait customWait(int seconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(seconds));
    }
}