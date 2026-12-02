package com.moviestreaming.data.model;

import java.math.BigDecimal;

public class Plan {

    private final int id;
    private final String name;
    private final BigDecimal price;
    private final String billingPeriod;
    private final String maxResolution;
    private final int maxDevices;
    private final boolean active;

    public Plan(int id, String name, BigDecimal price, String billingPeriod,
            String maxResolution, int maxDevices, boolean active) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.billingPeriod = billingPeriod;
        this.maxResolution = maxResolution;
        this.maxDevices = maxDevices;
        this.active = active;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getBillingPeriod() {
        return billingPeriod;
    }

    public String getMaxResolution() {
        return maxResolution;
    }

    public int getMaxDevices() {
        return maxDevices;
    }

    public boolean isActive() {
        return active;
    }
}
