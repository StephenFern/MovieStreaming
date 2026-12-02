package com.moviestreaming.rest.mapper;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.rmi.RemoteException;
import java.util.Map;

/** A RemoteException reaching here is an infra failure (timeout, unreachable Server JVM, unexpected error) - never a declared auth outcome; those have their own mappers. */
@Provider
public class RemoteExceptionMapper implements ExceptionMapper<RemoteException> {

    @Override
    public Response toResponse(RemoteException exception) {
        String message = exception.getMessage() != null ? exception.getMessage() : "The Server JVM is unavailable";
        return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of("error", message))
                .build();
    }
}
