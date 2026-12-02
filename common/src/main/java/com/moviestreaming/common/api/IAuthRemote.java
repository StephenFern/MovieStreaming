package com.moviestreaming.common.api;

import com.moviestreaming.common.exceptions.InvalidCredentialsException;
import com.moviestreaming.common.exceptions.UnauthorizedException;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IAuthRemote extends Remote {

    UserDTO register(String email, String password) throws RemoteException, InvalidCredentialsException;

    LoginResultDTO login(String email, String password) throws RemoteException, InvalidCredentialsException;

    void logout(String sessionId) throws RemoteException;

    UserDTO validateSession(String sessionId) throws RemoteException, UnauthorizedException;
}
