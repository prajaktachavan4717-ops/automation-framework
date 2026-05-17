package com.automation.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.automation.config.FrameworkConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * ExtentReports singleton manager.
 *
 * Usage:
 *   ExtentTest test = ReportUtils.createTest("Login – Valid credentials");
 *   test.pass("Login successful");
 *   ReportUtils.flush();
 */
public class ReportUtils {

    private static final Logger log = LogManager.getLogger(ReportUtils.class);
    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> testThread = new ThreadLocal<>();

    private ReportUtils() {}

    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            String reportPath = FrameworkConfig.getInstance().getReportDir()
                    + "/ExtentReport.html";

            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
            spark.config().setDocumentTitle("Automation Test Report");
            spark.config().setReportName("Test Execution Summary");
            spark.config().setTheme(Theme.DARK);
            spark.config().setEncoding("UTF-8");
            spark.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("OS",      System.getProperty("os.name"));
            extent.setSystemInfo("Java",    System.getProperty("java.version"));
            extent.setSystemInfo("Browser", FrameworkConfig.getInstance().getBrowser());
            extent.setSystemInfo("Env",     System.getProperty("env", "DEV"));

            log.info("ExtentReports initialised at: {}", reportPath);
        }
        return extent;
    }

    public static ExtentTest createTest(String name) {
        ExtentTest test = getInstance().createTest(name);
        testThread.set(test);
        return test;
    }

    public static ExtentTest createTest(String name, String description) {
        ExtentTest test = getInstance().createTest(name, description);
        testThread.set(test);
        return test;
    }

    public static ExtentTest getTest() {
        return testThread.get();
    }

    public static void flush() {
        if (extent != null) {
            extent.flush();
            log.info("ExtentReports flushed");
        }
    }

    public static void removeTest() {
        testThread.remove();
    }
}
