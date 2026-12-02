package com.moviestreaming.data.model;

import java.time.Instant;

public class PaymentRequest {

    private final int id;
    private final int userId;
    private final String userEmail;
    private final int planId;
    private final String planName;
    private final String status;
    private final String referenceNote;
    private final Instant createdAt;
    private final Instant reviewedAt;
    private final String rejectReason;

    public PaymentRequest(int id, int userId, String userEmail, int planId, String planName, String status,
            String referenceNote, Instant createdAt, Instant reviewedAt, String rejectReason) {
        this.id = id;
        this.userId = userId;
        this.userEmail = userEmail;
        this.planId = planId;
        this.planName = planName;
        this.status = status;
        this.referenceNote = referenceNote;
        this.createdAt = createdAt;
        this.reviewedAt = reviewedAt;
        this.rejectReason = rejectReason;
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public int getPlanId() {
        return planId;
    }

    public String getPlanName() {
        return planName;
    }

    public String getStatus() {
        return status;
    }

    public String getReferenceNote() {
        return referenceNote;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }

    public String getRejectReason() {
        return rejectReason;
    }
}
