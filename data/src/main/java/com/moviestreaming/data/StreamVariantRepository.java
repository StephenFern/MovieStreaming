package com.moviestreaming.data;

import com.moviestreaming.data.model.StreamVariant;

import java.util.List;

public interface StreamVariantRepository {

    List<StreamVariant> findReadyByMovieId(int movieId);

    void insertReady(int movieId, String resolution, int bitrate, String manifestKey);
}
