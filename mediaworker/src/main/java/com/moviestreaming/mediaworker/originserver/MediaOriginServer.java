package com.moviestreaming.mediaworker.originserver;

import com.moviestreaming.mediaworker.config.MediaWorkerConfig;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.SimpleFileServer;

import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Stands in for Nginx/a CDN until one exists - JDK-only
 * (com.sun.net.httpserver.SimpleFileServer, built in since 18), serving the
 * same output directory the Media Worker writes HLS files to. A real
 * deployment swaps this for Nginx by pointing streaming.properties'
 * mediaOrigin.baseUrl elsewhere - nothing else changes, since storage keys
 * (not full URLs) are what's persisted.
 *
 * Runs as its own process, deliberately separate from the Media Worker's
 * main(), so video bytes never pass through a JVM that also runs
 * application code.
 */
public class MediaOriginServer {

    private static final String DEFAULT_CONFIG_PATH = "resource/mediaworker.properties";

    public static void main(String[] args) throws Exception {
        Path configPath = Paths.get(System.getProperty("mediaworker.config", DEFAULT_CONFIG_PATH));
        MediaWorkerConfig config = MediaWorkerConfig.loadFromFile(configPath);

        Path root = config.getOutputDir().toAbsolutePath();
        Files.createDirectories(root);

        HttpServer server = SimpleFileServer.createFileServer(
                new InetSocketAddress(config.getOriginPort()), root, SimpleFileServer.OutputLevel.INFO);
        server.start();

        System.out.println("Media origin serving " + root.toAbsolutePath() + " on port " + config.getOriginPort());
        System.out.println("Media origin is ready.");
    }
}
