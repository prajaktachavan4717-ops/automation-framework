package com.automation.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for the Login page.
 * Extend BasePage – all helpers are inherited.
 */
public class LoginPage extends BasePage {

    // ── Locators ──────────────────────────────────────────────────────
    private final By usernameField  = By.id("username");
    private final By passwordField  = By.id("password");
    private final By loginButton    = By.cssSelector("button[type='submit']");
    private final By errorMessage   = By.id("flash");
    private final By successMessage = By.cssSelector(".flash.success");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    // ── Actions ───────────────────────────────────────────────────────
    public LoginPage open(String baseUrl) {
        navigateTo(baseUrl + "/login");
        log.info("Login page opened");
        return this;
    }

    public LoginPage enterUsername(String username) {
        type(usernameField, username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        type(passwordField, password);
        return this;
    }

    public void clickLogin() {
        click(loginButton);
        log.info("Login button clicked");
    }

    /** Convenience: enter credentials and submit. */
    public void login(String username, String password) {
        enterUsername(username)
                .enterPassword(password)
                .clickLogin();
    }

    // ── Assertions / state ────────────────────────────────────────────
    public boolean isErrorDisplayed() { return isDisplayed(errorMessage); }
    public String  getErrorMessage()  { return getText(errorMessage); }

    public boolean isLoginSuccessful() { return isDisplayed(successMessage); }
    public String  getSuccessMessage() { return getText(successMessage); }
}
