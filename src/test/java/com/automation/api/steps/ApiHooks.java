package com.automation.api.steps;

import io.cucumber.java.Before;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import io.restassured.RestAssured;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Cucumber hooks scoped to @api tagged scenarios.
 */
public class ApiHooks {

    private static final Logger log = LogManager.getLogger(ApiHooks.class);

    @Before(value = "@api", order = 1)
    public void beforeApiScenario(Scenario scenario) {
        log.info("=== [API] Starting: {} ===", scenario.getName());
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @After(value = "@api", order = 1)
    public void afterApiScenario(Scenario scenario) {
        log.info("=== [API] Finished: {} – {} ===", scenario.getName(), scenario.getStatus());
        RestAssured.reset();
    }
}
