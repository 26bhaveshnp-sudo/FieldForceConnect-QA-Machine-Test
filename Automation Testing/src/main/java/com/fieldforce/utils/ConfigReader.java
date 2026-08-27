package com.fieldforce.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ConfigReader {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = ConfigReader.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (input != null) {
                PROPERTIES.load(input);
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to load config.properties", e);
        }
    }

    private ConfigReader() {}

    /** Return value from: properties file → system property (-Dkey=val) → env var (for CI). */
    public static String get(String key) {
        // 1. config.properties has highest priority (local settings)
        String v = PROPERTIES.getProperty(key);
        if (v != null && !v.isBlank()) return v;

        // 2. JVM system property overrides (e.g. -Dusername=xxx on command line)
        v = System.getProperty(key);
        if (v != null && !v.isBlank()) return v;

        // 3. Environment variable last (CI/CD pipeline overrides)
        return System.getenv(key.toUpperCase().replace('.', '_'));
    }

    /** Like {@link #get} but throws if the value is missing or still a placeholder. */
    public static String required(String key) {
        String v = get(key);
        if (v == null || v.isBlank() || v.startsWith("YOUR_")) {
            throw new IllegalStateException("Missing required configuration: " + key);
        }
        return v;
    }
}
