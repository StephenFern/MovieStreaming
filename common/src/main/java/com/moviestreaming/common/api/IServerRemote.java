package com.moviestreaming.common.api;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
public interface IServerRemote extends Remote {

    List<MovieDTO> getAllMovies() throws RemoteException;

    MovieDTO getMovieById(int id) throws RemoteException;

    List<MovieDTO> searchMovies(String title) throws RemoteException;

    void addMovie(MovieDTO movie) throws RemoteException;

    boolean deleteMovie(int id) throws RemoteException;
}
