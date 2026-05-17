package com.automation.config;

/**
 * Environment switcher.  Pass -Denv=STAGING to pick an environment.
 */
public class EnvironmentConfig {

    public enum Env { DEV, STAGING, PROD }

    private final Env env;
    private final FrameworkConfig cfg = FrameworkConfig.getInstance();

    public EnvironmentConfig() {
        this.env = Env.valueOf(System.getProperty("env", "DEV").toUpperCase());
    }

    public String getBaseUrl() {
        return switch (env) {
            case DEV     -> "https://dev.example.com";
            case STAGING -> "https://staging.example.com";
            case PROD    -> cfg.getBaseUrl();
        };
    }

    public String getApiBaseUrl() {
        return switch (env) {
            case DEV     -> "https://dev-api.example.com";
            case STAGING -> "https://staging-api.example.com";
            case PROD    -> cfg.getApiBaseUrl();
        };
    }

    public Env getEnv() { return env; }
}
