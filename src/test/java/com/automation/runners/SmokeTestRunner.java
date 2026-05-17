package com.automation.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * Smoke suite: runs both @smoke UI and @smoke API scenarios.
 */
@CucumberOptions(
        features  = "src/test/resources/features",
        glue      = {
                "com.automation.ui.steps",
                "com.automation.ui.hooks",
                "com.automation.api.steps"
        },
        tags      = "@smoke",
        plugin    = {
                "pretty",
                "html:target/reports/smoke-report.html",
                "json:target/reports/smoke-report.json",
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
        },
        monochrome = true
)
public class SmokeTestRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = false)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
