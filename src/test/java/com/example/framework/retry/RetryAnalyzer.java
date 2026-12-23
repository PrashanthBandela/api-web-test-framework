package com.example.framework.retry;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

public class RetryAnalyzer implements IRetryAnalyzer {
    private int retries;

    @Override
    public synchronized boolean retry(ITestResult result) {
        int maximum = RetryListener.retryLimit();
        if (retries >= maximum) {
            return false;
        }
        retries++;
        System.err.printf("Retrying %s (retry %d of %d)%n",
                result.getMethod().getQualifiedName(), retries, maximum);
        return true;
    }
}
