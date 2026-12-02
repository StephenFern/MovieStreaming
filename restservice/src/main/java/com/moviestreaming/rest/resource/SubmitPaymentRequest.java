package com.moviestreaming.rest.resource;

/** POST body for submitting a manual UPI payment request. */
public class SubmitPaymentRequest {

    private int planId;
    private String referenceNote;

    public SubmitPaymentRequest() {
    }

    public int getPlanId() {
        return planId;
    }

    public void setPlanId(int planId) {
        this.planId = planId;
    }

    public String getReferenceNote() {
        return referenceNote;
    }

    public void setReferenceNote(String referenceNote) {
        this.referenceNote = referenceNote;
    }
}
