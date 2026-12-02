package com.moviestreaming.common.api;

import java.io.Serializable;

/** The Server JVM's authoritative answer: this movie's storage key, resolved to a URL by the Streaming JVM - never a signed guarantee yet (see architecture plan's noted limitation). */
public class PlaybackAuthorizationDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int movieId;
    private String masterManifestKey;

    public PlaybackAuthorizationDTO() {
    }

    public PlaybackAuthorizationDTO(int movieId, String masterManifestKey) {
        this.movieId = movieId;
        this.masterManifestKey = masterManifestKey;
    }

    public int getMovieId() {
        return movieId;
    }

    public void setMovieId(int movieId) {
        this.movieId = movieId;
    }

    public String getMasterManifestKey() {
        return masterManifestKey;
    }

    public void setMasterManifestKey(String masterManifestKey) {
        this.masterManifestKey = masterManifestKey;
    }
}
