package com.moviestreaming.data.repository;

import com.moviestreaming.data.DataAccessException;
import com.moviestreaming.data.PlanRepository;
import com.moviestreaming.data.model.Plan;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcPlanRepository implements PlanRepository {

    private static final String SELECT_COLUMNS =
            "id, name, price, billing_period, max_resolution, max_devices, active";

    private final DataSource dataSource;

    public JdbcPlanRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Plan> findAllActive() {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM plans WHERE active = TRUE ORDER BY price";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet rs = statement.executeQuery()) {
            return mapAll(rs);
        } catch (SQLException e) {
            throw new DataAccessException("findAllActive plans failed", e);
        }
    }

    @Override
    public List<Plan> findAll() {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM plans ORDER BY id";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet rs = statement.executeQuery()) {
            return mapAll(rs);
        } catch (SQLException e) {
            throw new DataAccessException("findAll plans failed", e);
        }
    }

    @Override
    public Optional<Plan> findById(int id) {
        try (Connection connection = dataSource.getConnection()) {
            return findById(connection, id);
        } catch (SQLException e) {
            throw new DataAccessException("findById plan failed", e);
        }
    }

    @Override
    public Optional<Plan> findById(Connection connection, int id) {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM plans WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("findById plan failed", e);
        }
    }

    @Override
    public Plan insert(Plan plan) {
        String sql = "INSERT INTO plans (name, price, billing_period, max_resolution, max_devices, active) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindPlanFields(statement, plan);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return new Plan(keys.getInt(1), plan.getName(), plan.getPrice(), plan.getBillingPeriod(),
                        plan.getMaxResolution(), plan.getMaxDevices(), plan.isActive());
            }
        } catch (SQLException e) {
            throw new DataAccessException("insert plan failed", e);
        }
    }

    @Override
    public Plan update(int id, Plan plan) {
        String sql = "UPDATE plans SET name = ?, price = ?, billing_period = ?, max_resolution = ?, "
                + "max_devices = ?, active = ? WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bindPlanFields(statement, plan);
            statement.setInt(7, id);
            statement.executeUpdate();
            return new Plan(id, plan.getName(), plan.getPrice(), plan.getBillingPeriod(),
                    plan.getMaxResolution(), plan.getMaxDevices(), plan.isActive());
        } catch (SQLException e) {
            throw new DataAccessException("update plan failed", e);
        }
    }

    @Override
    public void deactivate(int id) {
        String sql = "UPDATE plans SET active = FALSE WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("deactivate plan failed", e);
        }
    }

    private void bindPlanFields(PreparedStatement statement, Plan plan) throws SQLException {
        statement.setString(1, plan.getName());
        statement.setBigDecimal(2, plan.getPrice());
        statement.setString(3, plan.getBillingPeriod());
        statement.setString(4, plan.getMaxResolution());
        statement.setInt(5, plan.getMaxDevices());
        statement.setBoolean(6, plan.isActive());
    }

    private List<Plan> mapAll(ResultSet rs) throws SQLException {
        List<Plan> plans = new ArrayList<>();
        while (rs.next()) {
            plans.add(mapRow(rs));
        }
        return plans;
    }

    private Plan mapRow(ResultSet rs) throws SQLException {
        return new Plan(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getBigDecimal("price"),
                rs.getString("billing_period"),
                rs.getString("max_resolution"),
                rs.getInt("max_devices"),
                rs.getBoolean("active"));
    }
}
