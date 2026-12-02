package com.moviestreaming.data.model;

import java.math.BigDecimal;
import java.time.Instant;

public class Subscription {

    private final int id;
    private final int userId;
    private final int planId;
    private final String planName;
    private final BigDecimal priceAtActivation;
    private final String status;
    private final Instant startDate;
    private final Instant endDate;

    public Subscription(int id, int userId, int planId, String planName, BigDecimal priceAtActivation,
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

    public int getUserId() {
        return userId;
    }

    public int getPlanId() {
        return planId;
    }

    public String getPlanName() {
        return planName;
    }

    public BigDecimal getPriceAtActivation() {
        return priceAtActivation;
    }

    public String getStatus() {
        return status;
    }

    public Instant getStartDate() {
        return startDate;
    }

    public Instant getEndDate() {
        return endDate;
    }
}
