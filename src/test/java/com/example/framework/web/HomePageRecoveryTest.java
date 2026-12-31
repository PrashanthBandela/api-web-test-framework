package com.example.framework.web;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicInteger;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertThrows;

public class HomePageRecoveryTest {
    @Test
    public void retriesHomePageOnceAfterTimeout() {
        AtomicInteger navigations = new AtomicInteger();
        AutomationExercisePage page = new AutomationExercisePage(driver(navigations, true, false));

        page.openHome();

        assertEquals(navigations.get(), 2);
    }

    @Test
    public void reportsPersistentHomePageFailure() {
        AtomicInteger navigations = new AtomicInteger();
        AutomationExercisePage page = new AutomationExercisePage(driver(navigations, false, false));

        assertThrows(TimeoutException.class, page::openHome);
        assertEquals(navigations.get(), 2);
    }

    @Test
    public void retriesNavigationTimeout() {
        AtomicInteger navigations = new AtomicInteger();
        AutomationExercisePage page = new AutomationExercisePage(driver(navigations, true, true));

        page.openHome();

        assertEquals(navigations.get(), 2);
    }

    private WebDriver driver(AtomicInteger navigations, boolean succeedsOnRetry,
            boolean navigationTimesOut) {
        WebElement element = (WebElement) Proxy.newProxyInstance(
                WebElement.class.getClassLoader(), new Class<?>[] {WebElement.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("isDisplayed")) {
                        return true;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
        return (WebDriver) Proxy.newProxyInstance(
                WebDriver.class.getClassLoader(), new Class<?>[] {WebDriver.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "get":
                            navigations.incrementAndGet();
                            if (navigationTimesOut && navigations.get() == 1) {
                                throw new TimeoutException("Simulated navigation timeout");
                            }
                            return null;
                        case "findElement":
                            if (succeedsOnRetry && navigations.get() > 1) {
                                return element;
                            }
                            throw new NoSuchElementException("Simulated unavailable home page");
                        case "findElements":
                            return java.util.List.of();
                        case "getCurrentUrl":
                            return "https://example.test/";
                        case "getTitle":
                            return "Unavailable";
                        case "toString":
                            return "test driver";
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });
    }
}
