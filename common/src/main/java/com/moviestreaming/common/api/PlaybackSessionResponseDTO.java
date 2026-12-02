package com.moviestreaming.common.api;

import java.io.Serializable;

public class PlaybackSessionResponseDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String playbackSessionId;
    private int movieId;
    private String status;

    public PlaybackSessionResponseDTO() {
    }

    public PlaybackSessionResponseDTO(String playbackSessionId, int movieId, String status) {
        this.playbackSessionId = playbackSessionId;
        this.movieId = movieId;
        this.status = status;
    }

    public String getPlaybackSessionId() {
        return playbackSessionId;
    }

    public void setPlaybackSessionId(String playbackSessionId) {
        this.playbackSessionId = playbackSessionId;
    }

    public int getMovieId() {
        return movieId;
    }

    public void setMovieId(int movieId) {
        this.movieId = movieId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
