package com.moviestreaming.common.exceptions;

/**
 * Email already registered, or email/password did not match on login.
 *
 * <p>Plain checked {@link Exception}, not {@link java.rmi.RemoteException} - see
 * {@link UnauthorizedException} for why that distinction matters over RMI.
 */
public class InvalidCredentialsException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidCredentialsException(String message) {
        super(message);
    }
}
