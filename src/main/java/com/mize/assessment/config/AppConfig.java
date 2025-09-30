package com.mize.assessment.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class AppConfig {

    private static final String CONFIG_FILE = "application.properties";
    private static AppConfig instance;
    private final Properties properties;

    private AppConfig() {
        properties = new Properties();
        loadProperties();
    }

    public static synchronized AppConfig getInstance() {
        if (instance == null) {
            instance = new AppConfig();
        }
        return instance;
    }

    private void loadProperties() {
        try (InputStream input = new FileInputStream(CONFIG_FILE)) {
            properties.load(input);
        } catch (IOException e) {
            try (InputStream input = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
                if (input != null) {
                    properties.load(input);
                }
            } catch (IOException ex) {
            }
        }

        loadFromEnvironment();
    }

    private void loadFromEnvironment() {
        String apiKey = System.getenv("OPENEXCHANGERATES_API_KEY");
        if (apiKey != null && !apiKey.isEmpty()) {
            properties.setProperty("openexchangerates.api.key", apiKey);
        }

        String apiUrl = System.getenv("OPENEXCHANGERATES_API_URL");
        if (apiUrl != null && !apiUrl.isEmpty()) {
            properties.setProperty("openexchangerates.api.url", apiUrl);
        }
    }

    public String getApiKey() {
        String key = properties.getProperty("openexchangerates.api.key");
        if (key == null || key.isEmpty() || key.equals("YOUR_API_KEY_HERE")) {
            throw new IllegalStateException(
                "API key not configured. Please set it in application.properties or " +
                "environment variable OPENEXCHANGERATES_API_KEY"
            );
        }
        return key;
    }

    public String getApiUrl() {
        return properties.getProperty("openexchangerates.api.url",
            "https://openexchangerates.org/api/latest.json");
    }

    public String getFullApiUrl() {
        return getApiUrl() + "?app_id=" + getApiKey();
    }

    public long getMemoryExpirationMillis() {
        int hours = Integer.parseInt(properties.getProperty("storage.memory.expiration.hours", "1"));
        return hours * 60L * 60L * 1000L;
    }

    public long getFileExpirationMillis() {
        int hours = Integer.parseInt(properties.getProperty("storage.file.expiration.hours", "4"));
        return hours * 60L * 60L * 1000L;
    }

    public String getFilePath() {
        return properties.getProperty("storage.file.path", "exchange-rates.json");
    }
}

