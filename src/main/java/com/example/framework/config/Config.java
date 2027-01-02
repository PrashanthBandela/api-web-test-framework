package com.example.framework.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class Config {
    private static final Properties DEFAULTS = loadDefaults();

    private Config() {
    }

    private static Properties loadDefaults() {
        Properties properties = new Properties();
        try (InputStream input = Config.class.getResourceAsStream("/framework.properties")) {
            if (input == null) {
                throw new IllegalStateException("framework.properties was not found");
            }
            properties.load(input);
            return properties;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read framework.properties", e);
        }
    }

    public static String get(String key) {
        String value = System.getProperty(key, DEFAULTS.getProperty(key));
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Missing configuration: " + key);
        }
        return value;
    }

    public static boolean headless() {
        String value = get("browser.headless");
        if (!"true".equalsIgnoreCase(value) && !"false".equalsIgnoreCase(value)) {
            throw new IllegalArgumentException("browser.headless must be true or false");
        }
        return Boolean.parseBoolean(value);
    }

    public static boolean videoRecording() {
        String value = get("video.recording");
        if (!"true".equalsIgnoreCase(value) && !"false".equalsIgnoreCase(value)) {
            throw new IllegalArgumentException("video.recording must be true or false");
        }
        return Boolean.parseBoolean(value);
    }

    public static int waitSeconds() {
        int seconds = Integer.parseInt(get("wait.seconds"));
        if (seconds <= 0) {
            throw new IllegalArgumentException("wait.seconds must be positive");
        }
        return seconds;
    }
}
