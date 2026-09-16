package com.moviestreaming.rest;

import com.moviestreaming.common.api.MovieDTO;

import java.util.List;

public class RestClientTest {

    public static void main(String[] args) {

        try {

            MovieResource movieResource =
                    new MovieResource();

            System.out.println("Connected to Server JVM.");

            List<MovieDTO> movies =
                    movieResource.getMovies();

            System.out.println("\nMovies received:");

            for (MovieDTO movie : movies) {
                System.out.println(movie);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}