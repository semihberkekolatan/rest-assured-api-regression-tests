package com.testengineering.regression.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Merkezi konfigürasyon yöneticisi.
 * Öncelikle JVM sistem parametrelerini (-Dbase.url=...) kontrol eder,
 * tanımlı değilse src/test/resources/config.properties dosyasından okur.
 */
public final class ConfigManager {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = ConfigManager.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new IllegalStateException("config.properties dosyası classpath üzerinde bulunamadı!");
            }
            PROPERTIES.load(input);
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Konfigürasyon yüklenirken hata oluştu: " + e.getMessage());
        }
    }

    private ConfigManager() {
        // Utility sınıfı örneklenemez
    }

    public static String get(String key) {
        String systemValue = System.getProperty(key);
        if (systemValue != null && !systemValue.isBlank() && !systemValue.startsWith("${")) {
            return systemValue.trim();
        }
        String fileValue = PROPERTIES.getProperty(key);
        if (fileValue == null) {
            throw new IllegalArgumentException("Konfigürasyon anahtarı bulunamadı: " + key);
        }
        return fileValue.trim();
    }

    public static String getBaseUrl() {
        return get("base.url");
    }

    public static long getMaxResponseTimeMs() {
        return Long.parseLong(get("max.response.time.ms"));
    }
}
