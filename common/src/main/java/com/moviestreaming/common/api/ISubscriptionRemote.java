package com.moviestreaming.common.api;

import com.moviestreaming.common.exceptions.UnauthorizedException;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * Plans + the manual, no-gateway payment flow: a user pays the admin's UPI
 * ID outside the app and submits a request; an admin reviews it and, on
 * approval, the subscription is activated in the same step - there's no
 * independent gateway-driven payment lifecycle to keep separate from
 * subscription activation, so this merges what the architecture doc splits
 * into IPaymentRemote/ISubscriptionRemote.
 */
public interface ISubscriptionRemote extends Remote {

    List<PlanDTO> listPlans() throws RemoteException;

    List<PlanDTO> listAllPlansForAdmin(String sessionId) throws RemoteException, UnauthorizedException;

    PlanDTO createPlan(String sessionId, PlanDTO plan) throws RemoteException, UnauthorizedException;

    PlanDTO updatePlan(String sessionId, int planId, PlanDTO plan) throws RemoteException, UnauthorizedException;

    void deactivatePlan(String sessionId, int planId) throws RemoteException, UnauthorizedException;

    PaymentInstructionsDTO getPaymentInstructions() throws RemoteException;

    PaymentRequestDTO submitPaymentRequest(String sessionId, int planId, String referenceNote)
            throws RemoteException, UnauthorizedException;

    List<PaymentRequestDTO> listMyPaymentRequests(String sessionId) throws RemoteException, UnauthorizedException;

    SubscriptionDTO getMySubscription(String sessionId) throws RemoteException, UnauthorizedException;

    List<PaymentRequestDTO> listPendingPaymentRequests(String sessionId) throws RemoteException, UnauthorizedException;

    SubscriptionDTO approvePaymentRequest(String sessionId, int requestId) throws RemoteException, UnauthorizedException;

    void rejectPaymentRequest(String sessionId, int requestId, String reason) throws RemoteException, UnauthorizedException;
}
