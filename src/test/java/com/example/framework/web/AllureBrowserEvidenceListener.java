package com.example.framework.web;

import io.qameta.allure.Allure;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class AllureBrowserEvidenceListener implements ITestListener {
    private static final Logger LOGGER =
            Logger.getLogger(AllureBrowserEvidenceListener.class.getName());

    @Override
    public void onTestFailure(ITestResult result) {
        if (!(result.getInstance() instanceof AutomationExerciseTestBase test)
                || test.driver == null) {
            return;
        }
        captureEvidence(test.driver, result.getName());
    }

    static void captureEvidence(WebDriver driver, String name) {
        try {
            if (driver instanceof TakesScreenshot screenshotDriver) {
                byte[] screenshot = screenshotDriver.getScreenshotAs(OutputType.BYTES);
                Allure.addAttachment("Browser screenshot", "image/png",
                        new ByteArrayInputStream(screenshot), ".png");
            }
            String currentUrl = driver.getCurrentUrl();
            Allure.addAttachment("Browser URL", "text/plain",
                    new ByteArrayInputStream(currentUrl.getBytes(StandardCharsets.UTF_8)), ".txt");
        } catch (WebDriverException e) {
            LOGGER.log(Level.WARNING, "Could not capture browser evidence for failed test "
                    + name, e);
        }
    }
}
