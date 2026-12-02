package com.moviestreaming.common.api;

import java.io.Serializable;

public class StreamVariantDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String resolution;
    private int bitrate;
    private String manifestKey;

    public StreamVariantDTO() {
    }

    public StreamVariantDTO(String resolution, int bitrate, String manifestKey) {
        this.resolution = resolution;
        this.bitrate = bitrate;
        this.manifestKey = manifestKey;
    }

    public String getResolution() {
        return resolution;
    }

    public void setResolution(String resolution) {
        this.resolution = resolution;
    }

    public int getBitrate() {
        return bitrate;
    }

    public void setBitrate(int bitrate) {
        this.bitrate = bitrate;
    }

    public String getManifestKey() {
        return manifestKey;
    }

    public void setManifestKey(String manifestKey) {
        this.manifestKey = manifestKey;
    }
}
