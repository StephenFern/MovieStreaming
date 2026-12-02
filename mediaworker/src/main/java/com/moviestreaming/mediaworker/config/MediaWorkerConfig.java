package com.moviestreaming.mediaworker.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public final class MediaWorkerConfig {

    private final String ffmpegPath;
    private final int pollIntervalSeconds;
    private final int poolSize;
    private final Path outputDir;
    private final int originPort;

    private MediaWorkerConfig(String ffmpegPath, int pollIntervalSeconds, int poolSize, Path outputDir, int originPort) {
        this.ffmpegPath = ffmpegPath;
        this.pollIntervalSeconds = pollIntervalSeconds;
        this.poolSize = poolSize;
        this.outputDir = outputDir;
        this.originPort = originPort;
    }

    public static MediaWorkerConfig loadFromFile(Path path) {
        if (!Files.isReadable(path)) {
            throw new IllegalStateException("Media worker config not found or not readable: " + path.toAbsolutePath());
        }
        Properties properties = new Properties();
        try (InputStream in = Files.newInputStream(path)) {
            properties.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load media worker config from " + path.toAbsolutePath(), e);
        }
        return new MediaWorkerConfig(
                properties.getProperty("ffmpeg.path", "ffmpeg"),
                Integer.parseInt(properties.getProperty("poll.intervalSeconds", "5")),
                Integer.parseInt(properties.getProperty("pool.size", "1")),
                Paths.get(properties.getProperty("output.dir", "resource/output")),
                Integer.parseInt(properties.getProperty("origin.port", "8085")));
    }

    public String getFfmpegPath() {
        return ffmpegPath;
    }

    public int getPollIntervalSeconds() {
        return pollIntervalSeconds;
    }

    public int getPoolSize() {
        return poolSize;
    }

    public Path getOutputDir() {
        return outputDir;
    }

    public int getOriginPort() {
        return originPort;
    }
}
