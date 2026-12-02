package com.moviestreaming.common.exceptions;

/**
 * Session is missing/expired, or the resolved user lacks the required role.
 *
 * <p>Deliberately a plain checked {@link Exception}, not a {@link java.rmi.RemoteException}.
 * RMI wraps any RemoteException thrown from inside a remote method body in
 * {@link java.rmi.ServerException} on the client side, which would make a direct
 * {@code catch (UnauthorizedException e)} on the client never match. A distinct
 * checked exception declared in the remote interface's {@code throws} clause
 * crosses the RMI boundary unwrapped instead.
 */
public class UnauthorizedException extends Exception {

    private static final long serialVersionUID = 1L;

    public UnauthorizedException(String message) {
        super(message);
    }
}
