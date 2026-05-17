package com.automation.ui.hooks;

import com.automation.config.FrameworkConfig;
import com.automation.utils.DriverFactory;
import com.automation.utils.ScreenshotUtils;
import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Cucumber lifecycle hooks for UI scenarios.
 *
 *  @Before   – starts the driver (Selenium OR Playwright depending on config)
 *  @After    – captures screenshot on failure, quits driver
 *  @AfterStep– optional per-step screenshot (activated with tag @screenshot)
 */
public class UIHooks {

    private static final Logger log = LogManager.getLogger(UIHooks.class);
    private static final FrameworkConfig cfg = FrameworkConfig.getInstance();

    @Before(order = 1)
    public void setUp(Scenario scenario) {
        log.info("=== Starting Scenario: {} ===", scenario.getName());

        if ("playwright".equalsIgnoreCase(cfg.getExecutionEngine())) {
            DriverFactory.initPlaywright();
        } else {
            DriverFactory.initDriver();
        }
    }

    @After(order = 1)
    public void tearDown(Scenario scenario) {
        try {
            if (scenario.isFailed()) {
                log.warn("Scenario FAILED – capturing screenshot");
                if (!"playwright".equalsIgnoreCase(cfg.getExecutionEngine())) {
                    ScreenshotUtils.capture(DriverFactory.getDriver(), "FAIL_" + scenario.getName());
                }
            }
        } finally {
            if ("playwright".equalsIgnoreCase(cfg.getExecutionEngine())) {
                DriverFactory.quitPlaywright();
            } else {
                DriverFactory.quitDriver();
            }
        }
        log.info("=== Finished Scenario: {} – {} ===", scenario.getName(), scenario.getStatus());
    }

    /** Captures screenshot after every step for scenarios tagged @screenshot */
    @AfterStep
    public void afterStep(Scenario scenario) {
        if (scenario.getSourceTagNames().contains("@screenshot")) {
            if (!"playwright".equalsIgnoreCase(cfg.getExecutionEngine())) {
                ScreenshotUtils.capture(DriverFactory.getDriver(), "STEP_" + scenario.getName());
            }
        }
    }
}
