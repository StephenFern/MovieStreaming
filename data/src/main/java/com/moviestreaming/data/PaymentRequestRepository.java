package com.moviestreaming.data;

import com.moviestreaming.data.model.PaymentRequest;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface PaymentRequestRepository {

    PaymentRequest insert(int userId, int planId, String referenceNote);

    Optional<PaymentRequest> findById(int id);

    List<PaymentRequest> findByUser(int userId);

    List<PaymentRequest> findPending();

    void reject(int id, int reviewerId, String reason);

    /** Re-read inside the approval transaction so the status check and the update below see the same row. */
    Optional<PaymentRequest> findByIdForUpdate(Connection connection, int id);

    void markApproved(Connection connection, int id, int reviewerId);
}
