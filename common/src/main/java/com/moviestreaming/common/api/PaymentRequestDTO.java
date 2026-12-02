package com.moviestreaming.common.api;

import java.io.Serializable;
import java.time.Instant;

public class PaymentRequestDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private int userId;
    private String userEmail;
    private int planId;
    private String planName;
    private String status;
    private String referenceNote;
    private Instant createdAt;
    private Instant reviewedAt;
    private String rejectReason;

    public PaymentRequestDTO() {
    }

    public PaymentRequestDTO(int id, int userId, String userEmail, int planId, String planName,
            String status, String referenceNote, Instant createdAt, Instant reviewedAt, String rejectReason) {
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

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public int getPlanId() {
        return planId;
    }

    public void setPlanId(int planId) {
        this.planId = planId;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReferenceNote() {
        return referenceNote;
    }

    public void setReferenceNote(String referenceNote) {
        this.referenceNote = referenceNote;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(Instant reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }
}
