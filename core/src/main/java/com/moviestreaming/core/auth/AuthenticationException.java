package com.moviestreaming.core.auth;

/** Email already registered, or email/password did not match. Core stays RMI-agnostic; server maps this. */
public class AuthenticationException extends RuntimeException {

    public AuthenticationException(String message) {
        super(message);
    }
}
