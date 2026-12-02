package com.moviestreaming.data;

import com.moviestreaming.data.model.Plan;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface PlanRepository {

    List<Plan> findAllActive();

    List<Plan> findAll();

    Optional<Plan> findById(int id);

    /** Same read, participating in an existing transaction - used inside payment-request approval. */
    Optional<Plan> findById(Connection connection, int id);

    Plan insert(Plan plan);

    Plan update(int id, Plan plan);

    void deactivate(int id);
}
