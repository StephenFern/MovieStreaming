package com.moviestreaming.mediaworker;

import com.moviestreaming.mediaworker.config.MediaWorkerConfig;
import com.moviestreaming.mediaworker.consumer.MediaJobPoller;
import com.moviestreaming.mediaworker.transcoding.HLSGenerator;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class MediaWorkerApp {

    private static final String DEFAULT_CONFIG_PATH = "resource/mediaworker.properties";

    public static void main(String[] args) {
        try {
            System.out.println("Starting Media Worker JVM...");

            Path configPath = Paths.get(System.getProperty("mediaworker.config", DEFAULT_CONFIG_PATH));
            MediaWorkerConfig config = MediaWorkerConfig.loadFromFile(configPath);

            ThreadPoolExecutor transcodePool = new ThreadPoolExecutor(
                    config.getPoolSize(), config.getPoolSize(), 60, TimeUnit.SECONDS,
                    new ArrayBlockingQueue<>(50));

            HLSGenerator hlsGenerator = new HLSGenerator(config.getFfmpegPath());
            MediaJobPoller poller = new MediaJobPoller(
                    transcodePool, hlsGenerator, config.getOutputDir(), config.getPollIntervalSeconds());
            poller.start();

            System.out.println("ffmpeg: " + config.getFfmpegPath());
            System.out.println("Bounded transcode pool size: " + config.getPoolSize());
            System.out.println("Polling every " + config.getPollIntervalSeconds() + "s, output dir: "
                    + config.getOutputDir().toAbsolutePath());
            System.out.println("Media Worker JVM is ready.");

        } catch (Exception e) {
            System.err.println("Failed to start Media Worker JVM.");
            e.printStackTrace();
        }
    }
}
