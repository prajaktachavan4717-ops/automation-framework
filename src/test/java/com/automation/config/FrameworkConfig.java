package com.automation.config;

import lombok.Getter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Singleton config loader – reads config.properties then honours System properties overrides.
 * Usage:  FrameworkConfig.getInstance().getBrowser()
 */
@Getter
public class FrameworkConfig {

    private static final Logger log = LogManager.getLogger(FrameworkConfig.class);
    private static FrameworkConfig instance;
    private final Properties properties = new Properties();

    // ── UI ──────────────────────────────────────────────────────────
    private String browser;
    private String baseUrl;
    private long   implicitWait;
    private long   explicitWait;
    private long   pageLoadTimeout;
    private boolean headless;
    private String  executionEngine;   // "selenium" | "playwright"

    // ── API ─────────────────────────────────────────────────────────
    private String apiBaseUrl;
    private String apiAuthToken;
    private int    apiTimeout;

    // ── Reporting ────────────────────────────────────────────────────
    private String screenshotDir;
    private String reportDir;

    private FrameworkConfig() {
        loadProperties();
        initFields();
    }

    public static synchronized FrameworkConfig getInstance() {
        if (instance == null) instance = new FrameworkConfig();
        return instance;
    }

    private void loadProperties() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if (is != null) { properties.load(is); log.info("config.properties loaded"); }
            else log.warn("config.properties not found – defaults active");
        } catch (IOException e) { log.error("Failed loading config.properties", e); }
    }

    private void initFields() {
        browser         = get("browser",             "chrome");
        baseUrl         = get("base.url",            "https://the-internet.herokuapp.com");
        implicitWait    = getLong("implicit.wait",    10L);
        explicitWait    = getLong("explicit.wait",    20L);
        pageLoadTimeout = getLong("page.load.timeout",30L);
        headless        = getBoolean("headless",      false);
        executionEngine = get("execution.engine",    "selenium");

        apiBaseUrl      = get("api.base.url",        "https://jsonplaceholder.typicode.com");
        apiAuthToken    = get("api.auth.token",      "");
        apiTimeout      = getInt("api.timeout",      30);

        screenshotDir   = get("screenshot.dir",      "target/screenshots");
        reportDir       = get("report.dir",          "target/reports");
    }

    private String  get(String k, String  d) { return System.getProperty(k, properties.getProperty(k, d)); }
    private long    getLong(String k, long    d) { try { return Long.parseLong(get(k, String.valueOf(d))); } catch (NumberFormatException e) { return d; } }
    private int     getInt(String k, int     d) { try { return Integer.parseInt(get(k, String.valueOf(d))); } catch (NumberFormatException e) { return d; } }
    private boolean getBoolean(String k, boolean d) { return Boolean.parseBoolean(get(k, String.valueOf(d))); }
}
