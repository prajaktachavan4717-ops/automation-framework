package com.automation.ui.steps;

import com.automation.config.FrameworkConfig;
import com.automation.ui.pages.LoginPage;
import com.automation.utils.DriverFactory;
import io.cucumber.java.en.*;
import org.testng.Assert;

/**
 * Step definitions for Login feature.
 * Steps are shared across Selenium and Playwright contexts via DriverFactory.
 */
public class LoginSteps {

    private final FrameworkConfig cfg = FrameworkConfig.getInstance();
    private LoginPage loginPage;

    @Given("the user opens the login page")
    public void openLoginPage() {
        loginPage = new LoginPage(DriverFactory.getDriver());
        loginPage.open(cfg.getBaseUrl());
    }

    @When("the user enters username {string} and password {string}")
    public void enterCredentials(String username, String password) {
        loginPage.enterUsername(username);
        loginPage.enterPassword(password);
    }

    @When("the user clicks the login button")
    public void clickLoginButton() {
        loginPage.clickLogin();
    }

    @Then("the user should be logged in successfully")
    public void verifyLoginSuccess() {
        Assert.assertTrue(loginPage.isLoginSuccessful(),
                "Login success message not displayed");
    }

    @Then("an error message {string} should be displayed")
    public void verifyErrorMessage(String expectedMsg) {
        Assert.assertTrue(loginPage.isErrorDisplayed(), "No error message found");
        Assert.assertTrue(loginPage.getErrorMessage().contains(expectedMsg),
                "Expected: " + expectedMsg + " | Actual: " + loginPage.getErrorMessage());
    }

    @Then("the page title should contain {string}")
    public void verifyPageTitle(String title) {
        Assert.assertTrue(loginPage.getPageTitle().contains(title),
                "Title mismatch: " + loginPage.getPageTitle());
    }
}
