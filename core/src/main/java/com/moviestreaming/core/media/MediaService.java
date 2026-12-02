package com.moviestreaming.core.media;

import com.moviestreaming.common.api.MediaJobDTO;
import com.moviestreaming.common.api.StreamVariantDTO;
import com.moviestreaming.data.MediaJobRepository;
import com.moviestreaming.data.StreamVariantRepository;
import com.moviestreaming.data.model.MediaJob;

import java.util.List;
import java.util.stream.Collectors;

public class MediaService {

    private final MediaJobRepository mediaJobRepository;
    private final StreamVariantRepository streamVariantRepository;

    public MediaService(MediaJobRepository mediaJobRepository, StreamVariantRepository streamVariantRepository) {
        this.mediaJobRepository = mediaJobRepository;
        this.streamVariantRepository = streamVariantRepository;
    }

    public MediaJobDTO createMediaJob(int movieId, String sourcePath) {
        return toDto(mediaJobRepository.insert(movieId, sourcePath));
    }

    /** Returns null if nothing is pending - the poller treats that as "nothing to do this tick." */
    public MediaJobDTO claimNextPendingJob() {
        return mediaJobRepository.claimNextPending().map(this::toDto).orElse(null);
    }

    public void reportJobCompleted(int jobId, List<StreamVariantDTO> variants) {
        MediaJob job = mediaJobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Media job " + jobId + " not found"));
        for (StreamVariantDTO variant : variants) {
            streamVariantRepository.insertReady(job.getMovieId(), variant.getResolution(),
                    variant.getBitrate(), variant.getManifestKey());
        }
        mediaJobRepository.markCompleted(jobId);
    }

    public void reportJobFailed(int jobId, String errorMessage) {
        mediaJobRepository.markFailed(jobId, errorMessage);
    }

    public List<StreamVariantDTO> listReadyVariants(int movieId) {
        return streamVariantRepository.findReadyByMovieId(movieId).stream()
                .map(v -> new StreamVariantDTO(v.getResolution(), v.getBitrate(), v.getManifestKey()))
                .collect(Collectors.toList());
    }

    private MediaJobDTO toDto(MediaJob job) {
        return new MediaJobDTO(job.getId(), job.getMovieId(), job.getSourcePath(), job.getStatus(), job.getErrorMessage());
    }
}
