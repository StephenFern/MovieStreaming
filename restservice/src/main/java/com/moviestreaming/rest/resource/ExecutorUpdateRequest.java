package com.moviestreaming.rest.resource;

/** PUT body for /api/admin/executors/{name}. */
public class ExecutorUpdateRequest {

    private int corePoolSize;
    private int maxPoolSize;

    public ExecutorUpdateRequest() {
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
}
