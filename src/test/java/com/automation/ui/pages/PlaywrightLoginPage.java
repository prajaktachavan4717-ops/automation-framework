package com.automation.ui.pages;

import com.microsoft.playwright.Page;

/**
 * Playwright-flavoured Login page object.
 * Uses CSS selectors with the Playwright Page API.
 */
public class PlaywrightLoginPage extends PlaywrightBasePage {

    private static final String USERNAME = "#username";
    private static final String PASSWORD = "#password";
    private static final String LOGIN_BTN = "button[type='submit']";
    private static final String FLASH_MSG = "#flash";

    public PlaywrightLoginPage(Page page) {
        super(page);
    }

    public PlaywrightLoginPage open(String baseUrl) {
        navigateTo(baseUrl + "/login");
        return this;
    }

    public void login(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        click(LOGIN_BTN);
    }

    public boolean isSuccessMessageDisplayed() {
        waitForVisible(FLASH_MSG);
        return getText(FLASH_MSG).toLowerCase().contains("you logged into");
    }

    public boolean isErrorMessageDisplayed() {
        waitForVisible(FLASH_MSG);
        return getText(FLASH_MSG).toLowerCase().contains("invalid");
    }

    public String getFlashMessage() {
        waitForVisible(FLASH_MSG);
        return getText(FLASH_MSG);
    }
}
