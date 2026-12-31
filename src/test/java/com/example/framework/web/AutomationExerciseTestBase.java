package com.example.framework.web;

import com.example.framework.config.Config;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

public abstract class AutomationExerciseTestBase {
    protected static final String PASSWORD = "TestPassword!123";
    protected WebDriver driver;
    protected AutomationExercisePage page;
    protected Path downloadDirectory;

    @BeforeClass(alwaysRun = true)
    public void setUp() throws IOException {
        downloadDirectory = Files.createTempDirectory("automationexercise-downloads");
        ChromeOptions options = new ChromeOptions();
        if (Config.headless()) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1440,1000");
        Map<String, Object> preferences = new HashMap<>();
        preferences.put("download.default_directory", downloadDirectory.toAbsolutePath().toString());
        preferences.put("download.prompt_for_download", false);
        preferences.put("safebrowsing.enabled", true);
        options.setExperimentalOption("prefs", preferences);
        ChromeDriver chromeDriver = new ChromeDriver(options);
        chromeDriver.executeCdpCommand("Network.enable", Map.of());
        chromeDriver.executeCdpCommand("Network.setBlockedURLs", Map.of("urls", List.of(
                "*doubleclick.net*", "*googlesyndication.com*", "*googleadservices.com*")));
        driver = chromeDriver;
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        page = new AutomationExercisePage(driver);
    }

    @BeforeMethod(alwaysRun = true)
    public void openFreshSession() throws IOException {
        clearDownloads();
        String baseUrl = Config.get("web.baseUrl");
        if (driver.getCurrentUrl().startsWith(baseUrl)) {
            ((JavascriptExecutor) driver).executeScript(
                    "window.localStorage.clear(); window.sessionStorage.clear();");
        }
        driver.manage().deleteAllCookies();
        try {
            page.openHome();
        } catch (RuntimeException failure) {
            AllureBrowserEvidenceListener.captureEvidence(driver, "openFreshSession");
            throw failure;
        }
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (page != null) {
            page.deleteAccountIfLoggedIn();
        }
    }

    @AfterClass(alwaysRun = true)
    public void closeBrowser() throws IOException {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
        if (downloadDirectory != null && Files.exists(downloadDirectory)) {
            clearDownloads();
            Files.deleteIfExists(downloadDirectory);
        }
    }

    private void clearDownloads() throws IOException {
        try (var files = Files.list(downloadDirectory)) {
            for (Path file : files.toList()) {
                Files.deleteIfExists(file);
            }
        }
    }

    protected String registerUser() {
        String email = uniqueEmail();
        page.register("WebTestUser", email, PASSWORD);
        return email;
    }

    protected void addProductOne() {
        page.openProducts();
        page.addProductToCart(1);
        page.continueShopping();
    }

    protected static String uniqueEmail() {
        return "webtest" + System.nanoTime() + "@example.com";
    }
}
