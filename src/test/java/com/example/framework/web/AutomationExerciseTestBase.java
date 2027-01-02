package com.example.framework.web;

import com.example.framework.config.Config;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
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
    private static final AtomicLong VIDEO_SEQUENCE = new AtomicLong();
    protected WebDriver driver;
    protected AutomationExercisePage page;
    protected Path downloadDirectory;
    private ScreenVideoRecorder videoRecorder;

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
    public void openFreshSession(Method testMethod) throws IOException {
        clearDownloads();
        String baseUrl = Config.get("web.baseUrl");
        if (driver.getCurrentUrl().startsWith(baseUrl)) {
            ((JavascriptExecutor) driver).executeScript(
                    "window.localStorage.clear(); window.sessionStorage.clear();");
        }
        driver.manage().deleteAllCookies();
        if (Config.videoRecording()) {
            String filename = getClass().getSimpleName() + "-" + testMethod.getName()
                    + "-" + VIDEO_SEQUENCE.incrementAndGet() + ".mp4";
            videoRecorder = ScreenVideoRecorder.start(Path.of("target", "test-videos", filename));
        }
        try {
            page.openHome();
        } catch (RuntimeException failure) {
            AllureBrowserEvidenceListener.captureEvidence(driver, "openFreshSession");
            throw failure;
        }
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() throws IOException {
        RuntimeException cleanupFailure = null;
        try {
            if (page != null) {
                page.deleteAccountIfLoggedIn();
            }
        } catch (RuntimeException failure) {
            cleanupFailure = failure;
        }
        try {
            if (videoRecorder != null) {
                videoRecorder.stop();
                videoRecorder = null;
            }
        } catch (IOException failure) {
            if (cleanupFailure != null) {
                cleanupFailure.addSuppressed(failure);
            } else {
                throw failure;
            }
        }
        if (cleanupFailure != null) {
            throw cleanupFailure;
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
