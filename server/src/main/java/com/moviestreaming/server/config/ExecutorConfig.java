package com.moviestreaming.server.config;

public class ExecutorConfig {

    private final String name;
    private final int corePoolSize;
    private final int maxPoolSize;
    private final int maxAllowed;
    private final int queueCapacity;
    private final int keepAliveSeconds;

    public ExecutorConfig(String name, int corePoolSize, int maxPoolSize, int maxAllowed,
            int queueCapacity, int keepAliveSeconds) {
        this.name = name;
        this.corePoolSize = corePoolSize;
        this.maxPoolSize = maxPoolSize;
        this.maxAllowed = maxAllowed;
        this.queueCapacity = queueCapacity;
        this.keepAliveSeconds = keepAliveSeconds;
    }

    public String getName() {
        return name;
    }

    public int getCorePoolSize() {
        return corePoolSize;
    }

    public int getMaxPoolSize() {
        return maxPoolSize;
    }

    public int getMaxAllowed() {
        return maxAllowed;
    }

    public int getQueueCapacity() {
        return queueCapacity;
    }

    public int getKeepAliveSeconds() {
        return keepAliveSeconds;
    }
}
