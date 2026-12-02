package com.moviestreaming.data;

import com.moviestreaming.common.api.MovieDTO;

import java.util.List;
public interface MovieRepository {
    List<MovieDTO> findAll();

    MovieDTO findById(int id);

    List<MovieDTO> searchByTitle(String title);

    /** Always inserts - the id on {@code movie} is ignored; the returned DTO carries the server-assigned id. */
    MovieDTO save(MovieDTO movie);

    boolean deleteById(int id);
}
