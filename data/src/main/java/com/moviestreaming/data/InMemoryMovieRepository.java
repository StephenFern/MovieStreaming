package com.moviestreaming.data;


import com.moviestreaming.common.api.MovieDTO;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
public class InMemoryMovieRepository implements MovieRepository {
    private final Map<Integer, MovieDTO> movies =
            new ConcurrentHashMap<>();

    @Override
    public List<MovieDTO> findAll() {
        return new ArrayList<>(movies.values());
    }

    @Override
    public MovieDTO findById(int id) {
        return movies.get(id);
    }
    
    @Override
    public List<MovieDTO> searchByTitle(String title) {

        List<MovieDTO> result = new ArrayList<>();

        if (title == null || title.isBlank()) {
            return result;
        }

        String searchText = title.toLowerCase();

        for (MovieDTO movie : movies.values()) {

            if (movie.getTitle() != null &&
                movie.getTitle().toLowerCase().contains(searchText)) {

                result.add(movie);
            }
        }

        return result;
    }

    @Override
    public void save(MovieDTO movie) {

        if (movie == null) {
            throw new IllegalArgumentException("Movie cannot be null");
        }

        movies.put(movie.getId(), movie);
    }

    @Override
    public boolean deleteById(int id) {
        return movies.remove(id) != null;
    }
}
