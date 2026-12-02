package com.moviestreaming.rest.resource;

/** POST body for rejecting a payment request. */
public class RejectRequest {

    private String reason;

    public RejectRequest() {
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
