package com.moviestreaming.common.api;

import java.io.Serializable;

public class MediaJobDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private int movieId;
    private String sourcePath;
    private String status;
    private String errorMessage;

    public MediaJobDTO() {
    }

    public MediaJobDTO(int id, int movieId, String sourcePath, String status, String errorMessage) {
        this.id = id;
        this.movieId = movieId;
        this.sourcePath = sourcePath;
        this.status = status;
        this.errorMessage = errorMessage;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMovieId() {
        return movieId;
    }

    public void setMovieId(int movieId) {
        this.movieId = movieId;
    }

    public String getSourcePath() {
        return sourcePath;
    }

    public void setSourcePath(String sourcePath) {
        this.sourcePath = sourcePath;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
