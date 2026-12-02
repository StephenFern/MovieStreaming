package com.moviestreaming.data.repository;

import com.moviestreaming.data.DataAccessException;
import com.moviestreaming.data.StreamVariantRepository;
import com.moviestreaming.data.model.StreamVariant;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcStreamVariantRepository implements StreamVariantRepository {

    private final DataSource dataSource;

    public JdbcStreamVariantRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<StreamVariant> findReadyByMovieId(int movieId) {
        String sql = "SELECT movie_id, resolution, bitrate, manifest_key, status FROM movie_stream_variants "
                + "WHERE movie_id = ? AND status = 'READY'";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, movieId);
            try (ResultSet rs = statement.executeQuery()) {
                List<StreamVariant> variants = new ArrayList<>();
                while (rs.next()) {
                    variants.add(new StreamVariant(
                            rs.getInt("movie_id"),
                            rs.getString("resolution"),
                            rs.getInt("bitrate"),
                            rs.getString("manifest_key"),
                            rs.getString("status")));
                }
                return variants;
            }
        } catch (SQLException e) {
            throw new DataAccessException("findReadyByMovieId failed", e);
        }
    }

    @Override
    public void insertReady(int movieId, String resolution, int bitrate, String manifestKey) {
        String sql = "INSERT INTO movie_stream_variants (movie_id, resolution, bitrate, manifest_key, status) "
                + "VALUES (?, ?, ?, ?, 'READY')";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, movieId);
            statement.setString(2, resolution);
            statement.setInt(3, bitrate);
            statement.setString(4, manifestKey);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("insertReady stream variant failed", e);
        }
    }
}
