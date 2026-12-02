package com.moviestreaming.common.api;

import java.io.Serializable;
import java.math.BigDecimal;

public class PlanDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private BigDecimal price;
    private String billingPeriod;
    private String maxResolution;
    private int maxDevices;
    private boolean active;

    public PlanDTO() {
    }

    public PlanDTO(int id, String name, BigDecimal price, String billingPeriod,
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

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getBillingPeriod() {
        return billingPeriod;
    }

    public void setBillingPeriod(String billingPeriod) {
        this.billingPeriod = billingPeriod;
    }

    public String getMaxResolution() {
        return maxResolution;
    }

    public void setMaxResolution(String maxResolution) {
        this.maxResolution = maxResolution;
    }

    public int getMaxDevices() {
        return maxDevices;
    }

    public void setMaxDevices(int maxDevices) {
        this.maxDevices = maxDevices;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
