package com.automation.ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Base class for Playwright Page Objects.
 * Mirrors BasePage API so steps can target either engine with minimal changes.
 */
public abstract class PlaywrightBasePage {

    protected final Logger log = LogManager.getLogger(getClass());
    protected final Page page;

    protected PlaywrightBasePage(Page page) {
        this.page = page;
    }

    // ── Navigation ────────────────────────────────────────────────────
    protected void navigateTo(String url) {
        log.info("Playwright navigate: {}", url);
        page.navigate(url);
        page.waitForLoadState();
    }

    public String getCurrentUrl() { return page.url(); }
    public String getPageTitle()  { return page.title(); }

    // ── Interactions ──────────────────────────────────────────────────
    protected void click(String selector) {
        log.debug("Playwright click: {}", selector);
        page.click(selector);
    }

    protected void type(String selector, String text) {
        log.debug("Playwright type '{}' into {}", text, selector);
        page.fill(selector, text);
    }

    protected String getText(String selector) {
        return page.textContent(selector).trim();
    }

    protected String getValue(String selector) {
        return page.inputValue(selector);
    }

    protected boolean isVisible(String selector) {
        return page.isVisible(selector);
    }

    protected boolean isEnabled(String selector) {
        return page.isEnabled(selector);
    }

    // ── Waits ─────────────────────────────────────────────────────────
    protected void waitForVisible(String selector) {
        page.waitForSelector(selector, new Page.WaitForSelectorOptions()
                .setState(WaitForSelectorState.VISIBLE));
    }

    protected void waitForHidden(String selector) {
        page.waitForSelector(selector, new Page.WaitForSelectorOptions()
                .setState(WaitForSelectorState.HIDDEN));
    }

    protected void waitForUrl(String urlFragment) {
        page.waitForURL("**" + urlFragment + "**");
    }

    // ── Select ────────────────────────────────────────────────────────
    protected void selectOption(String selector, String value) {
        page.selectOption(selector, value);
    }

    // ── Locator (Playwright's preferred modern API) ────────────────────
    protected Locator locator(String selector) {
        return page.locator(selector);
    }

    // ── Screenshots ───────────────────────────────────────────────────
    protected byte[] screenshot() {
        return page.screenshot();
    }

    // ── JavaScript ────────────────────────────────────────────────────
    protected Object evalJS(String expression) {
        return page.evaluate(expression);
    }
}
