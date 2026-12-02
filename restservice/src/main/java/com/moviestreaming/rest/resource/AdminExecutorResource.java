package com.moviestreaming.rest.resource;

import com.moviestreaming.common.api.ExecutorStatsDTO;
import com.moviestreaming.common.exceptions.UnauthorizedException;
import com.moviestreaming.rest.client.RmiConnector;
import com.moviestreaming.rest.filter.SessionAuthFilter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

import java.rmi.RemoteException;
import java.util.List;

@Path("/admin")
@Produces(MediaType.APPLICATION_JSON)
public class AdminExecutorResource {

    @GET
    @Path("/executors")
    public List<ExecutorStatsDTO> listExecutors(@Context HttpServletRequest request) throws RemoteException, UnauthorizedException {
        return RmiConnector.admin().listExecutors(sessionId(request));
    }

    @PUT
    @Path("/executors/{name}")
    @Consumes(MediaType.APPLICATION_JSON)
    public ExecutorStatsDTO updateExecutor(@Context HttpServletRequest request,
            @PathParam("name") String name, ExecutorUpdateRequest body) throws RemoteException, UnauthorizedException {
        return RmiConnector.admin().updateExecutorConfig(
                sessionId(request), name, body.getCorePoolSize(), body.getMaxPoolSize());
    }

    @GET
    @Path("/audit-log")
    public List<String> auditLog(@Context HttpServletRequest request) throws RemoteException, UnauthorizedException {
        return RmiConnector.admin().listAuditLog(sessionId(request));
    }

    private String sessionId(HttpServletRequest request) {
        return (String) request.getAttribute(SessionAuthFilter.ATTR_SESSION_ID);
    }
}
