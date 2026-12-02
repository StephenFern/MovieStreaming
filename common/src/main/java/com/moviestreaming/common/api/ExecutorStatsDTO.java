package com.moviestreaming.common.api;

import java.io.Serializable;

public class ExecutorStatsDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;
    private int corePoolSize;
    private int maxPoolSize;
    private int maxAllowed;
    private int activeCount;
    private int queueSize;
    private long completedTaskCount;

    public ExecutorStatsDTO() {
    }

    public ExecutorStatsDTO(String name, int corePoolSize, int maxPoolSize, int maxAllowed,
            int activeCount, int queueSize, long completedTaskCount) {
        this.name = name;
        this.corePoolSize = corePoolSize;
        this.maxPoolSize = maxPoolSize;
        this.maxAllowed = maxAllowed;
        this.activeCount = activeCount;
        this.queueSize = queueSize;
        this.completedTaskCount = completedTaskCount;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCorePoolSize() {
        return corePoolSize;
    }

    public void setCorePoolSize(int corePoolSize) {
        this.corePoolSize = corePoolSize;
    }

    public int getMaxPoolSize() {
        return maxPoolSize;
    }

    public void setMaxPoolSize(int maxPoolSize) {
        this.maxPoolSize = maxPoolSize;
    }

    public int getMaxAllowed() {
        return maxAllowed;
    }

    public void setMaxAllowed(int maxAllowed) {
        this.maxAllowed = maxAllowed;
    }

    public int getActiveCount() {
        return activeCount;
    }

    public void setActiveCount(int activeCount) {
        this.activeCount = activeCount;
    }

    public int getQueueSize() {
        return queueSize;
    }

    public void setQueueSize(int queueSize) {
        this.queueSize = queueSize;
    }

    public long getCompletedTaskCount() {
        return completedTaskCount;
    }

    public void setCompletedTaskCount(long completedTaskCount) {
        this.completedTaskCount = completedTaskCount;
    }
}
