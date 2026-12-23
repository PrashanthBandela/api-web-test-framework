package com.example.framework.retry;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import org.testng.IAnnotationTransformer;
import org.testng.IExecutionListener;
import org.testng.annotations.ITestAnnotation;
import org.testng.internal.annotations.DisabledRetryAnalyzer;

public class RetryListener implements IAnnotationTransformer, IExecutionListener {
    @Override
    public void onExecutionStart() {
        retryLimit();
    }

    @Override
    public void transform(ITestAnnotation annotation, Class testClass,
            Constructor testConstructor, Method testMethod) {
        if (annotation.getRetryAnalyzerClass() == null
                || annotation.getRetryAnalyzerClass() == DisabledRetryAnalyzer.class) {
            annotation.setRetryAnalyzer(RetryAnalyzer.class);
        }
    }

    static int retryLimit() {
        String value = System.getProperty("test.retries", "0");
        try {
            int limit = Integer.parseInt(value);
            if (limit >= 0) {
                return limit;
            }
        } catch (NumberFormatException ignored) {
            // Report all invalid values consistently.
        }
        throw new IllegalArgumentException("test.retries must be a non-negative integer: " + value);
    }
}
