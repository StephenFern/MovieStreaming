package com.moviestreaming.common.api;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

public class SubscriptionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private int userId;
    private int planId;
    private String planName;
    private BigDecimal priceAtActivation;
    private String status;
    private Instant startDate;
    private Instant endDate;

    public SubscriptionDTO() {
    }

    public SubscriptionDTO(int id, int userId, int planId, String planName, BigDecimal priceAtActivation,
            String status, Instant startDate, Instant endDate) {
        this.id = id;
        this.userId = userId;
        this.planId = planId;
        this.planName = planName;
        this.priceAtActivation = priceAtActivation;
        this.status = status;
        this.startDate = startDate;
        this.endDate = endDate;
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

    public BigDecimal getPriceAtActivation() {
        return priceAtActivation;
    }

    public void setPriceAtActivation(BigDecimal priceAtActivation) {
        this.priceAtActivation = priceAtActivation;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getStartDate() {
        return startDate;
    }

    public void setStartDate(Instant startDate) {
        this.startDate = startDate;
    }

    public Instant getEndDate() {
        return endDate;
    }

    public void setEndDate(Instant endDate) {
        this.endDate = endDate;
    }

    /** Lazily-checked: no scheduler flips this - a lapsed subscription just reads as EXPIRED once past endDate. */
    public boolean isCurrentlyActive() {
        return "ACTIVE".equals(status) && endDate != null && Instant.now().isBefore(endDate);
    }
}
