package com.example.framework.web;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.annotations.Test;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

@Epic("Web")
@Feature("Navigation and contact")
public class AutomationExerciseNavigationTest extends AutomationExerciseTestBase {
    @Test(groups = {"web", "web-navigation"})
    public void testCase06ContactUsForm() throws IOException {
        page.openContactUs();
        Path attachment = Files.createTempFile("automationexercise-contact-", ".txt");
        try {
            Files.writeString(attachment, "Contact form test attachment");
            page.fillContactForm("Automation User", uniqueEmail(), attachment.toString());
            page.acceptAlert();
            page.waitForText("Success! Your details have been submitted successfully.");
        } finally {
            Files.deleteIfExists(attachment);
        }
    }

    @Test(groups = {"web", "web-navigation"})
    public void testCase07VerifyTestCasesPage() {
        page.openTestCases();
        assertTrue(driver.getCurrentUrl().endsWith("/test_cases"));
        page.waitForText("Test Cases");
    }

    @Test(groups = {"web", "web-navigation"})
    public void testCase25ScrollUpWithArrow() {
        page.scrollToBottom();
        page.scrollToTopWithArrow();
        assertTrue(driver.findElement(By.xpath(
                "//h2[contains(.,'Full-Fledged practice website for Automation Engineers')]")).isDisplayed());
    }

    @Test(groups = {"web", "web-navigation"})
    public void testCase26ScrollUpWithoutArrow() {
        page.scrollToBottom();
        page.scrollToTopWithoutArrow();
        assertTrue(driver.findElement(By.xpath(
                "//h2[contains(.,'Full-Fledged practice website for Automation Engineers')]")).isDisplayed());
        assertFalse(((Number) ((JavascriptExecutor) driver).executeScript("return window.pageYOffset"))
                .longValue() > 0L);
    }
}
