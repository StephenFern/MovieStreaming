package com.moviestreaming.data;

import com.moviestreaming.data.model.Subscription;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.Instant;
import java.util.Optional;

public interface SubscriptionRepository {

    Optional<Subscription> findActiveByUser(int userId);

    /** Cancels any existing ACTIVE row for the user - part of the approval transaction, not a standalone call. */
    void deactivateActiveForUser(Connection connection, int userId);

    Subscription create(Connection connection, int userId, int planId, String planName,
            BigDecimal priceAtActivation, Instant startDate, Instant endDate);
}
