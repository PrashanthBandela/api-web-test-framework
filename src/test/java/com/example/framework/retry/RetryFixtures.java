package com.example.framework.retry;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class RetryFixtures {
    public static class FlakyFixture {
        static final AtomicInteger attempts = new AtomicInteger();
        static final AtomicInteger setups = new AtomicInteger();
        static final AtomicInteger cleanups = new AtomicInteger();

        @BeforeMethod
        public void setUp() {
            setups.incrementAndGet();
        }

        @AfterMethod
        public void tearDown() {
            cleanups.incrementAndGet();
        }

        @Test
        public void failOnce() {
            if (attempts.incrementAndGet() == 1) {
                throw new AssertionError("First attempt fails");
            }
        }
    }

    public static class FailingFixture {
        static final AtomicInteger attempts = new AtomicInteger();

        @Test
        public void alwaysFails() {
            attempts.incrementAndGet();
            throw new AssertionError("Every attempt fails");
        }
    }

    public static class SkippedFixture {
        static final AtomicInteger attempts = new AtomicInteger();

        @Test
        public void skip() {
            attempts.incrementAndGet();
            throw new SkipException("Skipped deliberately");
        }
    }

    public static class ParallelFixture {
        static final AtomicInteger firstAttempts = new AtomicInteger();
        static final AtomicInteger secondAttempts = new AtomicInteger();
        static CountDownLatch firstInvocations;

        @Test
        public void first() throws InterruptedException {
            failFirstAttempt(firstAttempts);
        }

        @Test
        public void second() throws InterruptedException {
            failFirstAttempt(secondAttempts);
        }

        private void failFirstAttempt(AtomicInteger counter) throws InterruptedException {
            if (counter.incrementAndGet() == 1) {
                firstInvocations.countDown();
                if (!firstInvocations.await(5, TimeUnit.SECONDS)) {
                    throw new AssertionError("Tests did not run concurrently");
                }
                throw new AssertionError("First attempt fails");
            }
        }
    }
}
