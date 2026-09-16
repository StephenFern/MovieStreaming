package com.moviestreaming.rest;


import com.moviestreaming.common.api.IServerRemote;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
public class AdminMovieResource {
    private final IServerRemote server;

    public AdminMovieResource() {
        this.server = lookupServer();
    }

    private IServerRemote lookupServer() {

        try {
            Registry registry =
                    LocateRegistry.getRegistry(
                            "localhost",
                            1099
                    );

            return (IServerRemote)
                    registry.lookup("MovieServer");

        } catch (Exception e) {
            throw new RuntimeException(
                    "Unable to connect to Movie Server",
                    e
            );
        }
    }

    public boolean deleteMovie(int id) {

        try {
            return server.deleteMovie(id);

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to delete movie",
                    e
            );
        }
    }
}
