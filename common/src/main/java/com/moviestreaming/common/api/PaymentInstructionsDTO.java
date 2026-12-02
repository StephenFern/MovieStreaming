package com.moviestreaming.common.api;

import java.io.Serializable;

public class PaymentInstructionsDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String upiVpa;
    private String displayName;
    private String note;

    public PaymentInstructionsDTO() {
    }

    public PaymentInstructionsDTO(String upiVpa, String displayName, String note) {
        this.upiVpa = upiVpa;
        this.displayName = displayName;
        this.note = note;
    }

    public String getUpiVpa() {
        return upiVpa;
    }

    public void setUpiVpa(String upiVpa) {
        this.upiVpa = upiVpa;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
