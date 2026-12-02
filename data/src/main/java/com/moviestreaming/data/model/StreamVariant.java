package com.moviestreaming.data.model;

public class StreamVariant {

    private final int movieId;
    private final String resolution;
    private final int bitrate;
    private final String manifestKey;
    private final String status;

    public StreamVariant(int movieId, String resolution, int bitrate, String manifestKey, String status) {
        this.movieId = movieId;
        this.resolution = resolution;
        this.bitrate = bitrate;
        this.manifestKey = manifestKey;
        this.status = status;
    }

    public int getMovieId() {
        return movieId;
    }

    public String getResolution() {
        return resolution;
    }

    public int getBitrate() {
        return bitrate;
    }

    public String getManifestKey() {
        return manifestKey;
    }

    public String getStatus() {
        return status;
    }
}
