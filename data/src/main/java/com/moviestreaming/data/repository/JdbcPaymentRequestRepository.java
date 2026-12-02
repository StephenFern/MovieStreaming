package com.moviestreaming.data.repository;

import com.moviestreaming.data.DataAccessException;
import com.moviestreaming.data.PaymentRequestRepository;
import com.moviestreaming.data.model.PaymentRequest;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcPaymentRequestRepository implements PaymentRequestRepository {

    private static final String SELECT_SQL =
            "SELECT r.id, r.user_id, u.email AS user_email, r.plan_id, p.name AS plan_name, r.status, "
                    + "r.reference_note, r.created_at, r.reviewed_at, r.reject_reason "
                    + "FROM payment_requests r "
                    + "JOIN users u ON u.id = r.user_id "
                    + "JOIN plans p ON p.id = r.plan_id ";

    private final DataSource dataSource;

    public JdbcPaymentRequestRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public PaymentRequest insert(int userId, int planId, String referenceNote) {
        String sql = "INSERT INTO payment_requests (user_id, plan_id, reference_note) VALUES (?, ?, ?)";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, userId);
            statement.setInt(2, planId);
            statement.setString(3, referenceNote);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                int id = keys.getInt(1);
                return findById(id).orElseThrow(() -> new DataAccessException("insert verification failed", null));
            }
        } catch (SQLException e) {
            throw new DataAccessException("insert payment request failed", e);
        }
    }

    @Override
    public Optional<PaymentRequest> findById(int id) {
        String sql = SELECT_SQL + "WHERE r.id = ?";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("findById payment request failed", e);
        }
    }

    @Override
    public List<PaymentRequest> findByUser(int userId) {
        String sql = SELECT_SQL + "WHERE r.user_id = ? ORDER BY r.created_at DESC";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet rs = statement.executeQuery()) {
                return mapAll(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("findByUser payment requests failed", e);
        }
    }

    @Override
    public List<PaymentRequest> findPending() {
        String sql = SELECT_SQL + "WHERE r.status = 'PENDING_REVIEW' ORDER BY r.created_at";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet rs = statement.executeQuery()) {
            return mapAll(rs);
        } catch (SQLException e) {
            throw new DataAccessException("findPending payment requests failed", e);
        }
    }

    @Override
    public void reject(int id, int reviewerId, String reason) {
        String sql = "UPDATE payment_requests SET status = 'REJECTED', reviewed_by = ?, reviewed_at = ?, "
                + "reject_reason = ? WHERE id = ? AND status = 'PENDING_REVIEW'";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, reviewerId);
            statement.setTimestamp(2, Timestamp.from(Instant.now()));
            statement.setString(3, reason);
            statement.setInt(4, id);
            int updated = statement.executeUpdate();
            if (updated == 0) {
                throw new IllegalStateException("Payment request " + id + " is not pending review");
            }
        } catch (SQLException e) {
            throw new DataAccessException("reject payment request failed", e);
        }
    }

    @Override
    public Optional<PaymentRequest> findByIdForUpdate(Connection connection, int id) {
        String sql = SELECT_SQL + "WHERE r.id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("findByIdForUpdate payment request failed", e);
        }
    }

    @Override
    public void markApproved(Connection connection, int id, int reviewerId) {
        String sql = "UPDATE payment_requests SET status = 'APPROVED', reviewed_by = ?, reviewed_at = ? "
                + "WHERE id = ? AND status = 'PENDING_REVIEW'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, reviewerId);
            statement.setTimestamp(2, Timestamp.from(Instant.now()));
            statement.setInt(3, id);
            int updated = statement.executeUpdate();
            if (updated == 0) {
                throw new IllegalStateException("Payment request " + id + " is not pending review");
            }
        } catch (SQLException e) {
            throw new DataAccessException("markApproved payment request failed", e);
        }
    }

    private List<PaymentRequest> mapAll(ResultSet rs) throws SQLException {
        List<PaymentRequest> requests = new ArrayList<>();
        while (rs.next()) {
            requests.add(mapRow(rs));
        }
        return requests;
    }

    private PaymentRequest mapRow(ResultSet rs) throws SQLException {
        Timestamp reviewedAt = rs.getTimestamp("reviewed_at");
        return new PaymentRequest(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getString("user_email"),
                rs.getInt("plan_id"),
                rs.getString("plan_name"),
                rs.getString("status"),
                rs.getString("reference_note"),
                rs.getTimestamp("created_at").toInstant(),
                reviewedAt != null ? reviewedAt.toInstant() : null,
                rs.getString("reject_reason"));
    }
}
