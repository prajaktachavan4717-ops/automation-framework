package com.automation.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * TestNG runner for UI scenarios.
 *
 * Run a subset:  mvn test -Dcucumber.filter.tags="@login"
 * Parallel:      set parallel = true in @DataProvider
 */
@CucumberOptions(
        features  = "src/test/resources/features/ui",
        glue      = { "com.automation.ui.steps", "com.automation.ui.hooks" },
        tags      = "@ui",
        plugin    = {
                "pretty",
                "html:target/reports/ui-report.html",
                "json:target/reports/ui-report.json",
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
        },
        monochrome = true,
        dryRun     = false
)
public class UITestRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = false)   // set true for parallel scenario execution
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
