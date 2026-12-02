package com.moviestreaming.data.repository;

import com.moviestreaming.data.DataAccessException;
import com.moviestreaming.data.MediaJobRepository;
import com.moviestreaming.data.model.MediaJob;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;

public class JdbcMediaJobRepository implements MediaJobRepository {

    private static final String SELECT_COLUMNS = "id, movie_id, source_path, status, error_message";

    private final DataSource dataSource;

    public JdbcMediaJobRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public MediaJob insert(int movieId, String sourcePath) {
        String sql = "INSERT INTO media_jobs (movie_id, source_path) VALUES (?, ?)";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, movieId);
            statement.setString(2, sourcePath);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return new MediaJob(keys.getInt(1), movieId, sourcePath, "PENDING", null);
            }
        } catch (SQLException e) {
            throw new DataAccessException("insert media job failed", e);
        }
    }

    @Override
    public Optional<MediaJob> findById(int id) {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM media_jobs WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("findById media job failed", e);
        }
    }

    @Override
    public Optional<MediaJob> claimNextPending() {
        String selectSql = "SELECT " + SELECT_COLUMNS + " FROM media_jobs WHERE status = 'PENDING' ORDER BY id LIMIT 1";
        String updateSql = "UPDATE media_jobs SET status = 'PROCESSING', claimed_at = ? WHERE id = ? AND status = 'PENDING'";
        try (Connection connection = dataSource.getConnection()) {
            MediaJob candidate;
            try (PreparedStatement select = connection.prepareStatement(selectSql);
                    ResultSet rs = select.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                candidate = mapRow(rs);
            }
            try (PreparedStatement update = connection.prepareStatement(updateSql)) {
                update.setTimestamp(1, Timestamp.from(Instant.now()));
                update.setInt(2, candidate.getId());
                int updated = update.executeUpdate();
                if (updated == 0) {
                    return Optional.empty(); // lost the race to another claim between select and update
                }
            }
            return Optional.of(new MediaJob(candidate.getId(), candidate.getMovieId(), candidate.getSourcePath(),
                    "PROCESSING", null));
        } catch (SQLException e) {
            throw new DataAccessException("claimNextPending media job failed", e);
        }
    }

    @Override
    public void markCompleted(int id) {
        updateStatus(id, "COMPLETED", null);
    }

    @Override
    public void markFailed(int id, String errorMessage) {
        updateStatus(id, "FAILED", errorMessage);
    }

    private void updateStatus(int id, String status, String errorMessage) {
        String sql = "UPDATE media_jobs SET status = ?, error_message = ?, updated_at = ? WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setString(2, errorMessage);
            statement.setTimestamp(3, Timestamp.from(Instant.now()));
            statement.setInt(4, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("updateStatus media job failed", e);
        }
    }

    private MediaJob mapRow(ResultSet rs) throws SQLException {
        return new MediaJob(
                rs.getInt("id"),
                rs.getInt("movie_id"),
                rs.getString("source_path"),
                rs.getString("status"),
                rs.getString("error_message"));
    }
}
