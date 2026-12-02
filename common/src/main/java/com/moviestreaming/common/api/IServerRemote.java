package com.moviestreaming.common.api;

import com.moviestreaming.common.exceptions.UnauthorizedException;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface IServerRemote extends Remote {

    List<MovieDTO> getAllMovies() throws RemoteException;

    MovieDTO getMovieById(int id) throws RemoteException;

    List<MovieDTO> searchMovies(String title) throws RemoteException;

    MovieDTO addMovie(String sessionId, MovieDTO movie) throws RemoteException, UnauthorizedException;

    boolean deleteMovie(String sessionId, int id) throws RemoteException, UnauthorizedException;
}
