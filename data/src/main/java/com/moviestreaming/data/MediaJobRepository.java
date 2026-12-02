package com.moviestreaming.data;

import com.moviestreaming.data.model.MediaJob;

import java.util.Optional;

public interface MediaJobRepository {

    MediaJob insert(int movieId, String sourcePath);

    Optional<MediaJob> findById(int id);

    /** Atomically-enough for a single worker: picks the oldest PENDING row and marks it PROCESSING. Returns empty if none. */
    Optional<MediaJob> claimNextPending();

    void markCompleted(int id);

    void markFailed(int id, String errorMessage);
}
