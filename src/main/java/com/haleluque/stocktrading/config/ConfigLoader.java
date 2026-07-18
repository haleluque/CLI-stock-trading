package com.haleluque.stocktrading.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.haleluque.stocktrading.entity.MarketConfig;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigLoader implements MarketConfigRepository {

    public static final String DEFAULT_CLASSPATH = "config/market.json";
    public static final Path DEFAULT_FILE_PATH = Path.of("src/main/resources/config/market.json");

    private final ObjectMapper objectMapper;
    private final Path configFilePath;

    public ConfigLoader() {
        this(DEFAULT_FILE_PATH);
    }

    public ConfigLoader(Path configFilePath) {
        this(new ObjectMapper(), configFilePath);
    }

    public ConfigLoader(ObjectMapper objectMapper, Path configFilePath) {
        this.objectMapper = objectMapper;
        this.configFilePath = configFilePath;
    }

    @Override
    public MarketConfig load() {
        if (Files.exists(configFilePath)) {
            return loadFromFile(configFilePath);
        }
        return loadFromClasspath(DEFAULT_CLASSPATH);
    }

    public MarketConfig loadFromClasspath(String classpathPath) {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(classpathPath)) {
            if (inputStream == null) {
                throw new IllegalStateException(
                        "Configuration file not found on classpath: " + classpathPath);
            }
            return objectMapper.readValue(inputStream, MarketConfig.class);
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Failed to read configuration from: " + classpathPath, e);
        }
    }

    public MarketConfig loadFromFile(Path path) {
        try {
            return objectMapper.readValue(path.toFile(), MarketConfig.class);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read configuration from: " + path, e);
        }
    }

    @Override
    public void save(MarketConfig config) {
        try {
            Path parent = configFilePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(configFilePath.toFile(), config);
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Failed to save configuration to: " + configFilePath, e);
        }
    }

    public Path getConfigFilePath() {
        return configFilePath;
    }
}
