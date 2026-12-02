package com.moviestreaming.rest;

import com.moviestreaming.common.api.MovieDTO;
import com.moviestreaming.rest.client.RmiConnector;

import java.util.List;

/** Manual smoke test - run directly against a live ServerApp, no Tomcat needed. */
public class RestClientTest {

    public static void main(String[] args) {

        try {
            System.out.println("Connecting to Server JVM...");

            List<MovieDTO> movies = RmiConnector.server().getAllMovies();

            System.out.println("Connected. Movies received:");

            for (MovieDTO movie : movies) {
                System.out.println(movie);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
