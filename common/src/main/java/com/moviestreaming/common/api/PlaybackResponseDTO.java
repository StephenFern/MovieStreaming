package com.moviestreaming.common.api;

import java.io.Serializable;

public class PlaybackResponseDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String playbackSessionId;
    private String manifestUrl;

    public PlaybackResponseDTO() {
    }

    public PlaybackResponseDTO(String playbackSessionId, String manifestUrl) {
        this.playbackSessionId = playbackSessionId;
        this.manifestUrl = manifestUrl;
    }

    public String getPlaybackSessionId() {
        return playbackSessionId;
    }

    public void setPlaybackSessionId(String playbackSessionId) {
        this.playbackSessionId = playbackSessionId;
    }

    public String getManifestUrl() {
        return manifestUrl;
    }

    public void setManifestUrl(String manifestUrl) {
        this.manifestUrl = manifestUrl;
    }
}
