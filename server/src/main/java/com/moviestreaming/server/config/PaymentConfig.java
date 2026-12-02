package com.moviestreaming.server.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** The admin's UPI details for manual payment review, loaded from an external properties file. */
public final class PaymentConfig {

    private final String upiVpa;
    private final String displayName;
    private final String note;

    private PaymentConfig(String upiVpa, String displayName, String note) {
        this.upiVpa = upiVpa;
        this.displayName = displayName;
        this.note = note;
    }

    public static PaymentConfig loadFromFile(Path path) {
        if (!Files.isReadable(path)) {
            throw new IllegalStateException("Payment config not found or not readable: " + path.toAbsolutePath());
        }
        Properties properties = new Properties();
        try (InputStream in = Files.newInputStream(path)) {
            properties.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load payment config from " + path.toAbsolutePath(), e);
        }
        return new PaymentConfig(
                properties.getProperty("upi.vpa", ""),
                properties.getProperty("upi.displayName", ""),
                properties.getProperty("upi.note", ""));
    }

    public String getUpiVpa() {
        return upiVpa;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getNote() {
        return note;
    }
}
