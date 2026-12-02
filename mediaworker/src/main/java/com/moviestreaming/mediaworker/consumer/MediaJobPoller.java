package com.moviestreaming.mediaworker.consumer;

import com.moviestreaming.common.api.MediaJobDTO;
import com.moviestreaming.mediaworker.client.ServerConnector;
import com.moviestreaming.mediaworker.transcoding.HLSGenerator;

import java.nio.file.Path;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Polls the Server JVM for pending media jobs on an interval, instead of
 * consuming a Kafka topic - Kafka doesn't exist yet (named deviation in the
 * architecture plan). Transcoding itself runs on a separately bounded pool
 * so a slow ffmpeg run never blocks the next poll tick.
 */
public class MediaJobPoller {

    private final ScheduledExecutorService pollerThread = Executors.newSingleThreadScheduledExecutor();
    private final ThreadPoolExecutor transcodePool;
    private final HLSGenerator hlsGenerator;
    private final Path outputRoot;
    private final int pollIntervalSeconds;

    public MediaJobPoller(ThreadPoolExecutor transcodePool, HLSGenerator hlsGenerator, Path outputRoot, int pollIntervalSeconds) {
        this.transcodePool = transcodePool;
        this.hlsGenerator = hlsGenerator;
        this.outputRoot = outputRoot;
        this.pollIntervalSeconds = pollIntervalSeconds;
    }

    public void start() {
        pollerThread.scheduleWithFixedDelay(this::pollOnce, 0, pollIntervalSeconds, TimeUnit.SECONDS);
    }

    private void pollOnce() {
        try {
            MediaJobDTO job = ServerConnector.media().claimNextPendingJob();
            if (job == null) {
                return;
            }
            System.out.println("Claimed media job " + job.getId() + " for movie " + job.getMovieId());
            transcodePool.submit(() -> processJob(job));
        } catch (Exception e) {
            System.err.println("Poll tick failed: " + e.getMessage());
        }
    }

    private void processJob(MediaJobDTO job) {
        try {
            Path movieOutputDir = outputRoot.resolve("movies").resolve(String.valueOf(job.getMovieId()));
            var variants = hlsGenerator.generate(Path.of(job.getSourcePath()), movieOutputDir, job.getMovieId());
            ServerConnector.media().reportJobCompleted(job.getId(), variants);
            System.out.println("Media job " + job.getId() + " completed: " + variants.size() + " variant(s)");
        } catch (Exception e) {
            try {
                ServerConnector.media().reportJobFailed(job.getId(), e.getMessage());
            } catch (Exception reportFailure) {
                System.err.println("Could not report failure for job " + job.getId() + ": " + reportFailure.getMessage());
            }
            System.err.println("Media job " + job.getId() + " failed: " + e.getMessage());
        }
    }
}
