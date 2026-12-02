package com.moviestreaming.data.model;

public class MediaJob {

    private final int id;
    private final int movieId;
    private final String sourcePath;
    private final String status;
    private final String errorMessage;

    public MediaJob(int id, int movieId, String sourcePath, String status, String errorMessage) {
        this.id = id;
        this.movieId = movieId;
        this.sourcePath = sourcePath;
        this.status = status;
        this.errorMessage = errorMessage;
    }

    public int getId() {
        return id;
    }

    public int getMovieId() {
        return movieId;
    }

    public String getSourcePath() {
        return sourcePath;
    }

    public String getStatus() {
        return status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
