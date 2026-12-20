package com.library.startup;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Application settings loaded from {@code application.properties} on the classpath.
 * Any value can be overridden with a JVM system property of the same name (for example -Ddata.directory=/tmp/lib).
 */
public final class AppConfig {

    private static final String RESOURCE = "/application.properties";

    private final Properties properties;

    private AppConfig(Properties properties) {
        this.properties = properties;
    }

    public static AppConfig load() {
        Properties properties = new Properties();
        try (InputStream stream = AppConfig.class.getResourceAsStream(RESOURCE)) {
            if (stream != null) {
                properties.load(stream);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + RESOURCE, e);
        }
        return new AppConfig(properties);
    }

    public static AppConfig of(Properties properties) {
        return new AppConfig(properties);
    }

    public Path getDataDirectory() {
        return Path.of(get("data.directory", "data"));
    }

    public int getLoanPeriodDays() {
        return Integer.parseInt(get("loan.period.days", "14"));
    }

    public int getMaxActiveLoans() {
        return Integer.parseInt(get("loan.max.active", "5"));
    }

    public BigDecimal getFinePerDay() {
        return new BigDecimal(get("loan.fine.per.day", "0.50"));
    }

    public boolean isDemoDataEnabled() {
        return Boolean.parseBoolean(get("demo.data.enabled", "false"));
    }

    private String get(String key, String defaultValue) {
        return System.getProperty(key, properties.getProperty(key, defaultValue)).trim();
    }
}
