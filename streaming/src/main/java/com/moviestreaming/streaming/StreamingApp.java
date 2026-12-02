package com.moviestreaming.streaming;

import com.moviestreaming.streaming.config.StreamingConfig;
import com.moviestreaming.streaming.remote.StreamingRemoteImpl;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class StreamingApp {

    private static final String SERVICE_NAME = "StreamingServer";
    private static final String DEFAULT_CONFIG_PATH = "resource/streaming.properties";

    public static void main(String[] args) {
        try {
            System.out.println("Starting Streaming JVM...");

            Path configPath = Paths.get(System.getProperty("streaming.config", DEFAULT_CONFIG_PATH));
            StreamingConfig config = StreamingConfig.loadFromFile(configPath);

            StreamingRemoteImpl streamingServer = new StreamingRemoteImpl(config.getMediaOriginBaseUrl());

            Registry registry = LocateRegistry.createRegistry(config.getRmiPort());
            registry.rebind(SERVICE_NAME, streamingServer);

            System.out.println("RMI Registry started on port " + config.getRmiPort());
            System.out.println("StreamingServer bound with name: " + SERVICE_NAME);
            System.out.println("Media origin base URL: " + config.getMediaOriginBaseUrl());
            System.out.println("Streaming JVM is ready.");

        } catch (Exception e) {
            System.err.println("Failed to start Streaming JVM.");
            e.printStackTrace();
        }
    }
}
