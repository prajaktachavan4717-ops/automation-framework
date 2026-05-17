package com.automation.utils;

import com.automation.config.FrameworkConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Centralised wait utilities – wraps Selenium's explicit & fluent waits.
 */
public class WaitUtils {

    private static final Logger log = LogManager.getLogger(WaitUtils.class);
    private static final long TIMEOUT = FrameworkConfig.getInstance().getExplicitWait();

    private final WebDriver driver;
    private final WebDriverWait wait;

    public WaitUtils(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT));
    }

    /** Wait until element is visible. */
    public WebElement waitForVisibility(By locator) {
        log.debug("Waiting for visibility: {}", locator);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /** Wait until element is clickable. */
    public WebElement waitForClickability(By locator) {
        log.debug("Waiting for clickability: {}", locator);
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /** Wait until element is present in DOM (may not be visible). */
    public WebElement waitForPresence(By locator) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    /** Wait until all matching elements are visible. */
    public List<WebElement> waitForAllVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    /** Wait until element disappears. */
    public boolean waitForInvisibility(By locator) {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /** Wait until URL contains a given fragment. */
    public boolean waitForUrlContains(String fragment) {
        return wait.until(ExpectedConditions.urlContains(fragment));
    }

    /** Wait until page title contains text. */
    public boolean waitForTitleContains(String title) {
        return wait.until(ExpectedConditions.titleContains(title));
    }

    /** Fluent wait – polls every 500 ms, ignores StaleElement & NoSuchElement. */
    public WebElement fluentWait(By locator) {
        FluentWait<WebDriver> fw = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(TIMEOUT))
                .pollingEvery(Duration.ofMillis(500))
                .ignoring(StaleElementReferenceException.class)
                .ignoring(NoSuchElementException.class);
        return fw.until(d -> d.findElement(locator));
    }

    /** Wait for specific text inside element. */
    public boolean waitForText(By locator, String text) {
        return wait.until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    /** Wait with custom timeout (seconds). */
    public WebElement waitForVisibility(By locator, long timeoutSeconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }
}
