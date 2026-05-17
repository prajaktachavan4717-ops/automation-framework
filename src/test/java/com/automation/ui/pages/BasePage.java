package com.automation.ui.pages;

import com.automation.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/**
 * Base class for all Page Objects.
 * Provides common helpers: click, type, getText, select, hover, JS execution, etc.
 */
public abstract class BasePage {

    protected final Logger log = LogManager.getLogger(getClass());
    protected final WebDriver driver;
    protected final WaitUtils wait;
    protected final Actions actions;

    protected BasePage(WebDriver driver) {
        this.driver  = driver;
        this.wait    = new WaitUtils(driver);
        this.actions = new Actions(driver);
        PageFactory.initElements(driver, this);
    }

    // ── Navigation ────────────────────────────────────────────────────
    protected void navigateTo(String url) {
        log.info("Navigating to: {}", url);
        driver.get(url);
    }

    public String getCurrentUrl()   { return driver.getCurrentUrl(); }
    public String getPageTitle()    { return driver.getTitle(); }

    // ── Core interactions ─────────────────────────────────────────────
    protected void click(By locator) {
        log.debug("Click: {}", locator);
        wait.waitForClickability(locator).click();
    }

    protected void click(WebElement el) {
        wait.waitForClickability(el.getAccessibleName() != null
                ? By.xpath("//*[@accessible-name='" + el.getAccessibleName() + "']")
                : By.tagName(el.getTagName()));
        el.click();
    }

    protected void type(By locator, String text) {
        log.debug("Type '{}' into {}", text, locator);
        WebElement el = wait.waitForVisibility(locator);
        el.clear();
        el.sendKeys(text);
    }

    protected void clearAndType(By locator, String text) {
        WebElement el = wait.waitForVisibility(locator);
        el.sendKeys(Keys.CONTROL + "a");
        el.sendKeys(Keys.DELETE);
        el.sendKeys(text);
    }

    protected String getText(By locator) {
        return wait.waitForVisibility(locator).getText().trim();
    }

    protected String getAttribute(By locator, String attr) {
        return wait.waitForPresence(locator).getAttribute(attr);
    }

    protected boolean isDisplayed(By locator) {
        try { return driver.findElement(locator).isDisplayed(); }
        catch (NoSuchElementException e) { return false; }
    }

    protected boolean isEnabled(By locator) {
        try { return driver.findElement(locator).isEnabled(); }
        catch (NoSuchElementException e) { return false; }
    }

    // ── Select / Dropdown ─────────────────────────────────────────────
    protected void selectByText(By locator, String text) {
        new Select(wait.waitForVisibility(locator)).selectByVisibleText(text);
    }

    protected void selectByValue(By locator, String value) {
        new Select(wait.waitForVisibility(locator)).selectByValue(value);
    }

    protected void selectByIndex(By locator, int index) {
        new Select(wait.waitForVisibility(locator)).selectByIndex(index);
    }

    // ── Mouse actions ─────────────────────────────────────────────────
    protected void hover(By locator) {
        actions.moveToElement(wait.waitForVisibility(locator)).perform();
    }

    protected void doubleClick(By locator) {
        actions.doubleClick(wait.waitForClickability(locator)).perform();
    }

    protected void rightClick(By locator) {
        actions.contextClick(wait.waitForVisibility(locator)).perform();
    }

    protected void dragAndDrop(By source, By target) {
        actions.dragAndDrop(
                wait.waitForVisibility(source),
                wait.waitForVisibility(target)).perform();
    }

    // ── Lists ─────────────────────────────────────────────────────────
    protected List<WebElement> findElements(By locator) {
        return wait.waitForAllVisible(locator);
    }

    // ── JavaScript ────────────────────────────────────────────────────
    protected Object executeJS(String script, Object... args) {
        return ((JavascriptExecutor) driver).executeScript(script, args);
    }

    protected void scrollToElement(By locator) {
        executeJS("arguments[0].scrollIntoView(true);", driver.findElement(locator));
    }

    protected void jsClick(By locator) {
        executeJS("arguments[0].click();", driver.findElement(locator));
    }

    // ── Frames ────────────────────────────────────────────────────────
    protected void switchToFrame(By locator) {
        driver.switchTo().frame(wait.waitForPresence(locator));
    }

    protected void switchToDefaultContent() {
        driver.switchTo().defaultContent();
    }

    // ── Alerts ────────────────────────────────────────────────────────
    protected String getAlertText()  { return driver.switchTo().alert().getText(); }
    protected void   acceptAlert()   { driver.switchTo().alert().accept(); }
    protected void   dismissAlert()  { driver.switchTo().alert().dismiss(); }
}
