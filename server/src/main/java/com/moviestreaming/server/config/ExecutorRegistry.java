package com.moviestreaming.server.config;

import com.moviestreaming.common.api.ExecutorStatsDTO;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

/**
 * Named, independently-sized thread pools for the Server JVM's domain
 * services. Each entry is a live {@link ThreadPoolExecutor}, so an admin
 * resizing it (see {@link #updateConfig}) takes effect immediately -
 * {@code setCorePoolSize}/{@code setMaximumPoolSize} apply to a running
 * pool without dropping queued or in-flight work.
 */
public class ExecutorRegistry {

    private final Map<String, ThreadPoolExecutor> pools = new ConcurrentHashMap<>();
    private final Map<String, Integer> maxAllowed = new ConcurrentHashMap<>();

    public ExecutorRegistry(List<ExecutorConfig> configs) {
        for (ExecutorConfig config : configs) {
            ThreadPoolExecutor pool = new ThreadPoolExecutor(
                    config.getCorePoolSize(),
                    config.getMaxPoolSize(),
                    config.getKeepAliveSeconds(), TimeUnit.SECONDS,
                    new ArrayBlockingQueue<>(config.getQueueCapacity()),
                    namedThreadFactory(config.getName()));
            pools.put(config.getName(), pool);
            maxAllowed.put(config.getName(), config.getMaxAllowed());
        }
    }

    /** Runs {@code task} on the named executor and blocks for the result, mapping failures to RemoteException-friendly types at the call site. */
    public <T> T runOn(String executorName, Callable<T> task, long timeoutSeconds) throws Exception {
        ThreadPoolExecutor pool = require(executorName);
        Future<T> future = pool.submit(task);
        try {
            return future.get(timeoutSeconds, TimeUnit.SECONDS);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Exception ex) {
                throw ex;
            }
            throw new IllegalStateException(cause);
        } catch (TimeoutException e) {
            future.cancel(true);
            throw new IllegalStateException(executorName + " did not complete within " + timeoutSeconds + "s");
        }
    }

    public List<ExecutorStatsDTO> listStats() {
        return pools.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> toStats(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }

    /** Resizes a live pool, clamped to the executor's configured maxAllowed ceiling. Returns the (possibly clamped) resulting stats. */
    public ExecutorStatsDTO updateConfig(String executorName, int requestedCore, int requestedMax) {
        ThreadPoolExecutor pool = require(executorName);
        int ceiling = maxAllowed.get(executorName);

        int newMax = Math.min(Math.max(requestedMax, 1), ceiling);
        int newCore = Math.min(Math.max(requestedCore, 1), newMax);

        // ThreadPoolExecutor rejects core > max transiently; order the two
        // setters so the invariant core <= max never breaks mid-update.
        if (newMax >= pool.getCorePoolSize()) {
            pool.setMaximumPoolSize(newMax);
            pool.setCorePoolSize(newCore);
        } else {
            pool.setCorePoolSize(newCore);
            pool.setMaximumPoolSize(newMax);
        }

        return toStats(executorName, pool);
    }

    public void shutdownAll() {
        pools.values().forEach(ThreadPoolExecutor::shutdown);
    }

    private ThreadPoolExecutor require(String executorName) {
        ThreadPoolExecutor pool = pools.get(executorName);
        if (pool == null) {
            throw new IllegalArgumentException("Unknown executor: " + executorName);
        }
        return pool;
    }

    private ExecutorStatsDTO toStats(String name, ThreadPoolExecutor pool) {
        return new ExecutorStatsDTO(
                name,
                pool.getCorePoolSize(),
                pool.getMaximumPoolSize(),
                maxAllowed.get(name),
                pool.getActiveCount(),
                pool.getQueue().size(),
                pool.getCompletedTaskCount());
    }

    private static java.util.concurrent.ThreadFactory namedThreadFactory(String poolName) {
        return new java.util.concurrent.ThreadFactory() {
            private int counter = 0;

            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, poolName + "-" + (++counter));
                t.setDaemon(true);
                return t;
            }
        };
    }
}
