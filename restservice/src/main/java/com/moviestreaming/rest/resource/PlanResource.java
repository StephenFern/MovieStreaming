package com.moviestreaming.rest.resource;

import com.moviestreaming.common.api.PlanDTO;
import com.moviestreaming.common.exceptions.UnauthorizedException;
import com.moviestreaming.rest.client.RmiConnector;
import com.moviestreaming.rest.filter.SessionAuthFilter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

import java.rmi.RemoteException;
import java.util.List;

@Path("/plans")
@Produces(MediaType.APPLICATION_JSON)
public class PlanResource {

    @GET
    public List<PlanDTO> listPlans() throws RemoteException {
        return RmiConnector.subscription().listPlans();
    }

    @GET
    @Path("/admin")
    public List<PlanDTO> listAllPlansForAdmin(@Context HttpServletRequest request)
            throws RemoteException, UnauthorizedException {
        return RmiConnector.subscription().listAllPlansForAdmin(sessionId(request));
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public PlanDTO createPlan(@Context HttpServletRequest request, PlanDTO plan)
            throws RemoteException, UnauthorizedException {
        return RmiConnector.subscription().createPlan(sessionId(request), plan);
    }

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public PlanDTO updatePlan(@Context HttpServletRequest request, @PathParam("id") int id, PlanDTO plan)
            throws RemoteException, UnauthorizedException {
        return RmiConnector.subscription().updatePlan(sessionId(request), id, plan);
    }

    @DELETE
    @Path("/{id}")
    public void deactivatePlan(@Context HttpServletRequest request, @PathParam("id") int id)
            throws RemoteException, UnauthorizedException {
        RmiConnector.subscription().deactivatePlan(sessionId(request), id);
    }

    private String sessionId(HttpServletRequest request) {
        return (String) request.getAttribute(SessionAuthFilter.ATTR_SESSION_ID);
    }
}
