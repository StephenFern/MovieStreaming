package com.moviestreaming.server;

import com.moviestreaming.common.api.IServerRemote;
import com.moviestreaming.common.api.MovieDTO;
import com.moviestreaming.core.MovieService;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class ServerImpl extends UnicastRemoteObject
        implements IServerRemote {

    private static final long serialVersionUID = 1L;

    private final MovieService movieService;

    public ServerImpl(MovieService movieService)
            throws RemoteException {

        this.movieService = movieService;
    }

    @Override
    public List<MovieDTO> getAllMovies()
            throws RemoteException {

        return movieService.getAllMovies();
    }

    @Override
    public MovieDTO getMovieById(int id)
            throws RemoteException {

        return movieService.getMovieById(id);
    }

    @Override
    public List<MovieDTO> searchMovies(String title)
            throws RemoteException {

        return movieService.searchMovies(title);
    }

    @Override
    public void addMovie(MovieDTO movie)
            throws RemoteException {

        movieService.addMovie(movie);
    }

    @Override
    public boolean deleteMovie(int id)
            throws RemoteException {

        return movieService.deleteMovie(id);
    }
}