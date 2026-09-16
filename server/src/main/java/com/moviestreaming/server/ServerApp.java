package com.moviestreaming.server;


import com.moviestreaming.core.MovieService;
import com.moviestreaming.data.InMemoryMovieRepository;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
public class ServerApp {
    private static final int RMI_PORT = 1099;
    private static final String SERVICE_NAME = "MovieServer";

    public static void main(String[] args) {

        try {
            System.out.println("Starting Movie Streaming Server...");

            // 1. Create repository
            InMemoryMovieRepository repository =
                    new InMemoryMovieRepository();

            // 2. Create service
            MovieService movieService =
                    new MovieService(repository);

            // 3. Create remote server object
            ServerImpl server =
                    new ServerImpl(movieService);

            // 4. Start RMI registry
            Registry registry =
                    LocateRegistry.createRegistry(RMI_PORT);

            // 5. Bind remote object
            registry.rebind(SERVICE_NAME, server);

            System.out.println(
                    "RMI Registry started on port " + RMI_PORT);

            System.out.println(
                    "MovieServer bound with name: " + SERVICE_NAME);

            System.out.println(
                    "Movie Streaming Server is ready.");

        } catch (Exception e) {
            System.err.println(
                    "Failed to start Movie Streaming Server.");

            e.printStackTrace();
        }
    }
}
