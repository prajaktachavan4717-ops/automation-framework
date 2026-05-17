package com.automation.utils;

import com.automation.config.FrameworkConfig;
import com.microsoft.playwright.*;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;

/**
 * DriverFactory – manages both Selenium WebDriver and Playwright Browser instances.
 *
 * Thread-safe via ThreadLocal so parallel test suites work out of the box.
 *
 * Selenium usage:
 *   DriverFactory.initDriver();
 *   WebDriver driver = DriverFactory.getDriver();
 *   DriverFactory.quitDriver();
 *
 * Playwright usage:
 *   DriverFactory.initPlaywright();
 *   Page page = DriverFactory.getPlaywrightPage();
 *   DriverFactory.quitPlaywright();
 */
public class DriverFactory {

    private static final Logger log = LogManager.getLogger(DriverFactory.class);
    private static final FrameworkConfig cfg = FrameworkConfig.getInstance();

    // ── Selenium ────────────────────────────────────────────────────────
    private static final ThreadLocal<WebDriver> driverThread = new ThreadLocal<>();

    public static void initDriver() {
        WebDriver driver = createSeleniumDriver(cfg.getBrowser());
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(cfg.getImplicitWait()));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(cfg.getPageLoadTimeout()));
        driver.manage().window().maximize();
        driverThread.set(driver);
        log.info("Selenium WebDriver initialised: {}", cfg.getBrowser());
    }

    public static WebDriver getDriver() {
        WebDriver d = driverThread.get();
        if (d == null) throw new IllegalStateException("WebDriver not initialised – call DriverFactory.initDriver() first");
        return d;
    }

    public static void quitDriver() {
        WebDriver d = driverThread.get();
        if (d != null) { d.quit(); driverThread.remove(); log.info("Selenium WebDriver closed"); }
    }

    private static WebDriver createSeleniumDriver(String browser) {
        boolean headless = cfg.isHeadless();
        return switch (browser.toLowerCase()) {
            case "firefox" -> {
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions opts = new FirefoxOptions();
                if (headless) opts.addArguments("--headless");
                yield new FirefoxDriver(opts);
            }
            case "edge" -> {
                WebDriverManager.edgedriver().setup();
                EdgeOptions opts = new EdgeOptions();
                if (headless) opts.addArguments("--headless");
                yield new EdgeDriver(opts);
            }
            default -> {
                WebDriverManager.chromedriver().setup();
                ChromeOptions opts = new ChromeOptions();
                if (headless) opts.addArguments("--headless=new");
                opts.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--disable-gpu");
                yield new ChromeDriver(opts);
            }
        };
    }

    // ── Playwright ──────────────────────────────────────────────────────
    private static final ThreadLocal<Playwright>         playwright    = new ThreadLocal<>();
    private static final ThreadLocal<Browser>            pwBrowser     = new ThreadLocal<>();
    private static final ThreadLocal<BrowserContext>     pwContext     = new ThreadLocal<>();
    private static final ThreadLocal<Page>               pwPage        = new ThreadLocal<>();

    public static void initPlaywright() {
        Playwright pw = Playwright.create();
        BrowserType.LaunchOptions opts = new BrowserType.LaunchOptions().setHeadless(cfg.isHeadless());

        Browser browser = switch (cfg.getBrowser().toLowerCase()) {
            case "firefox" -> pw.firefox().launch(opts);
            case "webkit"  -> pw.webkit().launch(opts);
            default        -> pw.chromium().launch(opts);
        };

        BrowserContext ctx = browser.newContext(new Browser.NewContextOptions().setViewportSize(1920, 1080));
        Page page = ctx.newPage();

        playwright.set(pw);
        pwBrowser.set(browser);
        pwContext.set(ctx);
        pwPage.set(page);
        log.info("Playwright initialised: {}", cfg.getBrowser());
    }

    public static Page getPlaywrightPage() {
        Page p = pwPage.get();
        if (p == null) throw new IllegalStateException("Playwright not initialised – call DriverFactory.initPlaywright() first");
        return p;
    }

    public static void quitPlaywright() {
        if (pwContext.get()  != null) { pwContext.get().close();  pwContext.remove(); }
        if (pwBrowser.get()  != null) { pwBrowser.get().close();  pwBrowser.remove(); }
        if (playwright.get() != null) { playwright.get().close(); playwright.remove(); }
        pwPage.remove();
        log.info("Playwright closed");
    }
}
