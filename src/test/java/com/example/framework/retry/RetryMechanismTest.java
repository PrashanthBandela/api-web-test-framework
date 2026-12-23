package com.example.framework.retry;

import com.example.framework.retry.RetryFixtures.FailingFixture;
import com.example.framework.retry.RetryFixtures.FlakyFixture;
import com.example.framework.retry.RetryFixtures.ParallelFixture;
import com.example.framework.retry.RetryFixtures.SkippedFixture;
import io.qameta.allure.testng.AllureTestNg;
import java.util.concurrent.CountDownLatch;
import org.testng.TestListenerAdapter;
import org.testng.TestNG;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertThrows;

public class RetryMechanismTest {
    @Test
    public void noRetriesByDefault() {
        runWithLimit("0", FlakyFixture.class, 1, 0, 1, 0);
    }

    @Test
    public void retriesFailureAndRepeatsMethodSetupAndCleanup() {
        runWithLimit("1", FlakyFixture.class, 2, 1, 0, 1);
        assertEquals(FlakyFixture.setups.get(), 2);
        assertEquals(FlakyFixture.cleanups.get(), 2);
    }

    @Test
    public void exhaustedRetriesStillFail() {
        runWithLimit("2", FailingFixture.class, 3, 0, 1, 2);
    }

    @Test
    public void skipsAreNotRetried() {
        runWithLimit("2", SkippedFixture.class, 1, 0, 0, 1);
    }

    @Test
    public void parallelMethodsHaveIndependentRetryCounts() {
        String old = System.getProperty("test.retries");
        try {
            System.setProperty("test.retries", "1");
            ParallelFixture.firstAttempts.set(0);
            ParallelFixture.secondAttempts.set(0);
            ParallelFixture.firstInvocations = new CountDownLatch(2);
            TestListenerAdapter results = new TestListenerAdapter();
            TestNG testng = new TestNG();
            testng.setListenersToSkipFromBeingWiredInViaServiceLoaders(AllureTestNg.class.getName());
            testng.setUseDefaultListeners(false);
            testng.setVerbose(0);
            testng.setTestClasses(new Class<?>[] {ParallelFixture.class});
            testng.setParallel("methods");
            testng.setThreadCount(2);
            testng.addListener(results);
            testng.run();
            assertEquals(ParallelFixture.firstAttempts.get(), 2);
            assertEquals(ParallelFixture.secondAttempts.get(), 2);
            assertEquals(results.getPassedTests().size(), 2);
            assertEquals(results.getFailedTests().size(), 0);
            assertEquals(results.getSkippedTests().size(), 2);
        } finally {
            restoreLimit(old);
        }
    }

    @Test
    public void rejectsInvalidLimits() {
        String old = System.getProperty("test.retries");
        try {
            System.setProperty("test.retries", "-1");
            assertThrows(IllegalArgumentException.class, RetryListener::retryLimit);
            System.setProperty("test.retries", "abc");
            assertThrows(IllegalArgumentException.class, RetryListener::retryLimit);
        } finally {
            restoreLimit(old);
        }
    }

    private void runWithLimit(String limit, Class<?> fixture, int expectedAttempts,
            int expectedPassed, int expectedFailed, int expectedSkipped) {
        String old = System.getProperty("test.retries");
        FlakyFixture.attempts.set(0);
        FlakyFixture.setups.set(0);
        FlakyFixture.cleanups.set(0);
        FailingFixture.attempts.set(0);
        SkippedFixture.attempts.set(0);
        try {
            System.setProperty("test.retries", limit);
            TestListenerAdapter results = new TestListenerAdapter();
            TestNG testng = new TestNG();
            testng.setListenersToSkipFromBeingWiredInViaServiceLoaders(AllureTestNg.class.getName());
            testng.setUseDefaultListeners(false);
            testng.setVerbose(0);
            testng.setTestClasses(new Class<?>[] {fixture});
            testng.addListener(results);
            testng.run();
            int actualAttempts = fixture == FlakyFixture.class ? FlakyFixture.attempts.get()
                    : fixture == FailingFixture.class ? FailingFixture.attempts.get()
                    : SkippedFixture.attempts.get();
            assertEquals(actualAttempts, expectedAttempts);
            assertEquals(results.getPassedTests().size(), expectedPassed);
            assertEquals(results.getFailedTests().size(), expectedFailed);
            assertEquals(results.getSkippedTests().size(), expectedSkipped);
        } finally {
            restoreLimit(old);
        }
    }

    private static void restoreLimit(String value) {
        if (value == null) {
            System.clearProperty("test.retries");
        } else {
            System.setProperty("test.retries", value);
        }
    }

}
