package com.moviestreaming.common.api;

import java.io.Serializable;

public class PlaybackRequestDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String userSessionId;
    private int movieId;

    public PlaybackRequestDTO() {
    }

    public PlaybackRequestDTO(String userSessionId, int movieId) {
        this.userSessionId = userSessionId;
        this.movieId = movieId;
    }

    public String getUserSessionId() {
        return userSessionId;
    }

    public void setUserSessionId(String userSessionId) {
        this.userSessionId = userSessionId;
    }

    public int getMovieId() {
        return movieId;
    }

    public void setMovieId(int movieId) {
        this.movieId = movieId;
    }
}
