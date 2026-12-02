package com.moviestreaming.core.auth;

/** Session is missing/expired, or the resolved user lacks the required role. Core stays RMI-agnostic; server maps this. */
public class AccessDeniedException extends RuntimeException {

    public AccessDeniedException(String message) {
        super(message);
    }
}
