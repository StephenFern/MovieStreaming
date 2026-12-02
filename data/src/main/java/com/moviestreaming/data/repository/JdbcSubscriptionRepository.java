package com.moviestreaming.data.repository;

import com.moviestreaming.data.DataAccessException;
import com.moviestreaming.data.SubscriptionRepository;
import com.moviestreaming.data.model.Subscription;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;

public class JdbcSubscriptionRepository implements SubscriptionRepository {

    private static final String SELECT_SQL =
            "SELECT s.id, s.user_id, s.plan_id, p.name AS plan_name, s.price_at_activation, s.status, "
                    + "s.start_date, s.end_date "
                    + "FROM subscriptions s JOIN plans p ON p.id = s.plan_id ";

    private final DataSource dataSource;

    public JdbcSubscriptionRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Optional<Subscription> findActiveByUser(int userId) {
        String sql = SELECT_SQL + "WHERE s.user_id = ? AND s.status = 'ACTIVE' AND s.end_date > ?";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setTimestamp(2, Timestamp.from(Instant.now()));
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("findActiveByUser subscription failed", e);
        }
    }

    @Override
    public void deactivateActiveForUser(Connection connection, int userId) {
        String sql = "UPDATE subscriptions SET status = 'CANCELLED' WHERE user_id = ? AND status = 'ACTIVE'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("deactivateActiveForUser failed", e);
        }
    }

    @Override
    public Subscription create(Connection connection, int userId, int planId, String planName,
            BigDecimal priceAtActivation, Instant startDate, Instant endDate) {
        String sql = "INSERT INTO subscriptions (user_id, plan_id, price_at_activation, status, start_date, end_date) "
                + "VALUES (?, ?, ?, 'ACTIVE', ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, userId);
            statement.setInt(2, planId);
            statement.setBigDecimal(3, priceAtActivation);
            statement.setTimestamp(4, Timestamp.from(startDate));
            statement.setTimestamp(5, Timestamp.from(endDate));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return new Subscription(keys.getInt(1), userId, planId, planName, priceAtActivation,
                        "ACTIVE", startDate, endDate);
            }
        } catch (SQLException e) {
            throw new DataAccessException("create subscription failed", e);
        }
    }

    private Subscription mapRow(ResultSet rs) throws SQLException {
        return new Subscription(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getInt("plan_id"),
                rs.getString("plan_name"),
                rs.getBigDecimal("price_at_activation"),
                rs.getString("status"),
                rs.getTimestamp("start_date").toInstant(),
                rs.getTimestamp("end_date").toInstant());
    }
}
