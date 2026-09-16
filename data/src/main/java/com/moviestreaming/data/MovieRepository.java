package com.moviestreaming.data;

import com.moviestreaming.common.api.MovieDTO;

import java.util.List;
public interface MovieRepository {
    List<MovieDTO> findAll();

    MovieDTO findById(int id);

    List<MovieDTO> searchByTitle(String title);

    void save(MovieDTO movie);

    boolean deleteById(int id);
}
