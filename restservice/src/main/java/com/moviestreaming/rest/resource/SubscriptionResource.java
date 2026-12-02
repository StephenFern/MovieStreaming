package com.moviestreaming.rest.resource;

import com.moviestreaming.common.api.PaymentInstructionsDTO;
import com.moviestreaming.common.api.PaymentRequestDTO;
import com.moviestreaming.common.api.SubscriptionDTO;
import com.moviestreaming.common.exceptions.UnauthorizedException;
import com.moviestreaming.rest.client.RmiConnector;
import com.moviestreaming.rest.filter.SessionAuthFilter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

import java.rmi.RemoteException;
import java.util.List;

@Path("/subscriptions")
@Produces(MediaType.APPLICATION_JSON)
public class SubscriptionResource {

    @GET
    @Path("/payment-instructions")
    public PaymentInstructionsDTO getPaymentInstructions() throws RemoteException {
        return RmiConnector.subscription().getPaymentInstructions();
    }

    @GET
    @Path("/me")
    public SubscriptionDTO getMySubscription(@Context HttpServletRequest request)
            throws RemoteException, UnauthorizedException {
        return RmiConnector.subscription().getMySubscription(sessionId(request));
    }

    @POST
    @Path("/payment-requests")
    @Consumes(MediaType.APPLICATION_JSON)
    public PaymentRequestDTO submitPaymentRequest(@Context HttpServletRequest request, SubmitPaymentRequest body)
            throws RemoteException, UnauthorizedException {
        return RmiConnector.subscription().submitPaymentRequest(sessionId(request), body.getPlanId(), body.getReferenceNote());
    }

    @GET
    @Path("/payment-requests/mine")
    public List<PaymentRequestDTO> listMyPaymentRequests(@Context HttpServletRequest request)
            throws RemoteException, UnauthorizedException {
        return RmiConnector.subscription().listMyPaymentRequests(sessionId(request));
    }

    @GET
    @Path("/payment-requests/pending")
    public List<PaymentRequestDTO> listPendingPaymentRequests(@Context HttpServletRequest request)
            throws RemoteException, UnauthorizedException {
        return RmiConnector.subscription().listPendingPaymentRequests(sessionId(request));
    }

    @POST
    @Path("/payment-requests/{id}/approve")
    public SubscriptionDTO approvePaymentRequest(@Context HttpServletRequest request, @PathParam("id") int id)
            throws RemoteException, UnauthorizedException {
        return RmiConnector.subscription().approvePaymentRequest(sessionId(request), id);
    }

    @POST
    @Path("/payment-requests/{id}/reject")
    @Consumes(MediaType.APPLICATION_JSON)
    public void rejectPaymentRequest(@Context HttpServletRequest request, @PathParam("id") int id, RejectRequest body)
            throws RemoteException, UnauthorizedException {
        RmiConnector.subscription().rejectPaymentRequest(sessionId(request), id, body.getReason());
    }

    private String sessionId(HttpServletRequest request) {
        return (String) request.getAttribute(SessionAuthFilter.ATTR_SESSION_ID);
    }
}
