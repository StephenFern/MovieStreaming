package com.moviestreaming.core;

import com.moviestreaming.common.api.MovieDTO;
import com.moviestreaming.data.MovieRepository;

import java.util.List;

public class MovieService {

    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public List<MovieDTO> getAllMovies() {
        return movieRepository.findAll();
    }

    public MovieDTO getMovieById(int id) {
        return movieRepository.findById(id);
    }

    public List<MovieDTO> searchMovies(String title) {
        return movieRepository.searchByTitle(title);
    }

    public MovieDTO addMovie(MovieDTO movie) {
        return movieRepository.save(movie);
    }

    public boolean deleteMovie(int id) {
        return movieRepository.deleteById(id);
    }
}