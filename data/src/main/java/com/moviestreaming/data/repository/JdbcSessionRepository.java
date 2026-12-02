package com.moviestreaming.data.repository;

import com.moviestreaming.data.DataAccessException;
import com.moviestreaming.data.SessionRepository;
import com.moviestreaming.data.model.Session;

import javax.sql.DataSource;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

public class JdbcSessionRepository implements SessionRepository {

    private final DataSource dataSource;
    private final SecureRandom random = new SecureRandom();

    public JdbcSessionRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Session create(int userId, Duration ttl) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String sessionId = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        Instant expiresAt = Instant.now().plus(ttl);

        String sql = "INSERT INTO user_sessions (session_id, user_id, expires_at) VALUES (?, ?, ?)";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, sessionId);
            statement.setInt(2, userId);
            statement.setTimestamp(3, Timestamp.from(expiresAt));
            statement.executeUpdate();
            return new Session(sessionId, userId, expiresAt);
        } catch (SQLException e) {
            throw new DataAccessException("create session failed", e);
        }
    }

    @Override
    public Optional<Session> findValid(String sessionId) {
        if (sessionId == null) {
            return Optional.empty();
        }
        String sql = "SELECT session_id, user_id, expires_at, revoked_at FROM user_sessions "
                + "WHERE session_id = ? AND revoked_at IS NULL AND expires_at > ?";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, sessionId);
            statement.setTimestamp(2, Timestamp.from(Instant.now()));
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Session session = new Session(
                        rs.getString("session_id"),
                        rs.getInt("user_id"),
                        rs.getTimestamp("expires_at").toInstant());
                return Optional.of(session);
            }
        } catch (SQLException e) {
            throw new DataAccessException("findValid session failed", e);
        }
    }

    @Override
    public void revoke(String sessionId) {
        String sql = "UPDATE user_sessions SET revoked_at = ? WHERE session_id = ? AND revoked_at IS NULL";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setTimestamp(1, Timestamp.from(Instant.now()));
            statement.setString(2, sessionId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("revoke session failed", e);
        }
    }
}
