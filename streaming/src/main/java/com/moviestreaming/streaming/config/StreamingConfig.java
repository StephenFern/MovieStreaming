package com.moviestreaming.streaming.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class StreamingConfig {

    private final String mediaOriginBaseUrl;
    private final int rmiPort;

    private StreamingConfig(String mediaOriginBaseUrl, int rmiPort) {
        this.mediaOriginBaseUrl = mediaOriginBaseUrl;
        this.rmiPort = rmiPort;
    }

    public static StreamingConfig loadFromFile(Path path) {
        if (!Files.isReadable(path)) {
            throw new IllegalStateException("Streaming config not found or not readable: " + path.toAbsolutePath());
        }
        Properties properties = new Properties();
        try (InputStream in = Files.newInputStream(path)) {
            properties.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load streaming config from " + path.toAbsolutePath(), e);
        }
        return new StreamingConfig(
                properties.getProperty("mediaOrigin.baseUrl", "http://localhost:8085"),
                Integer.parseInt(properties.getProperty("rmi.port", "1199")));
    }

    public String getMediaOriginBaseUrl() {
        return mediaOriginBaseUrl;
    }

    public int getRmiPort() {
        return rmiPort;
    }
}
