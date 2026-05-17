package com.automation.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * TestNG runner for API scenarios.
 */
@CucumberOptions(
        features  = "src/test/resources/features/api",
        glue      = { "com.automation.api.steps" },
        tags      = "@api",
        plugin    = {
                "pretty",
                "html:target/reports/api-report.html",
                "json:target/reports/api-report.json",
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
        },
        monochrome = true,
        dryRun     = false
)
public class ApiTestRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = true)   // API tests are stateless – safe to parallelise
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
