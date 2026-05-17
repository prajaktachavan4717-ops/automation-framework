package com.automation.utils;

import com.automation.config.FrameworkConfig;
import io.qameta.allure.Allure;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Screenshot helper – saves to disk AND attaches to Allure report.
 */
public class ScreenshotUtils {

    private static final Logger log = LogManager.getLogger(ScreenshotUtils.class);
    private static final String SCREENSHOT_DIR = FrameworkConfig.getInstance().getScreenshotDir();

    private ScreenshotUtils() {}

    /**
     * Captures a screenshot, saves it to target/screenshots/<name>_<timestamp>.png,
     * and attaches it to Allure.
     * @return absolute file path or empty string on failure
     */
    public static String capture(WebDriver driver, String name) {
        try {
            byte[] bytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);

            // Attach to Allure
            Allure.addAttachment(name, "image/png", new ByteArrayInputStream(bytes), "png");

            // Save to file
            String ts   = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS").format(new Date());
            String path = SCREENSHOT_DIR + "/" + name + "_" + ts + ".png";
            File file   = new File(path);
            FileUtils.writeByteArrayToFile(file, bytes);
            log.info("Screenshot saved: {}", path);
            return file.getAbsolutePath();
        } catch (IOException e) {
            log.error("Failed to save screenshot: {}", e.getMessage());
            return "";
        }
    }
}
