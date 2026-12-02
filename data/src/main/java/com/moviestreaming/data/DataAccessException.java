package com.moviestreaming.data;

/** Wraps SQLException so repository interfaces (and the core layer above them) stay checked-exception-free. */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
