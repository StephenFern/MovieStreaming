package com.moviestreaming.data.repository;

import com.moviestreaming.common.api.MovieDTO;
import com.moviestreaming.data.DataAccessException;
import com.moviestreaming.data.MovieRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class JdbcMovieRepository implements MovieRepository {

    private final DataSource dataSource;

    public JdbcMovieRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<MovieDTO> findAll() {
        String sql = "SELECT id, title, genre, release_year FROM movies ORDER BY id";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet rs = statement.executeQuery()) {
            List<MovieDTO> movies = new ArrayList<>();
            while (rs.next()) {
                movies.add(mapRow(rs));
            }
            return movies;
        } catch (SQLException e) {
            throw new DataAccessException("findAll movies failed", e);
        }
    }

    @Override
    public MovieDTO findById(int id) {
        String sql = "SELECT id, title, genre, release_year FROM movies WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("findById movie failed", e);
        }
    }

    @Override
    public List<MovieDTO> searchByTitle(String title) {
        if (title == null || title.isBlank()) {
            return new ArrayList<>();
        }
        String sql = "SELECT id, title, genre, release_year FROM movies WHERE LOWER(title) LIKE ? ORDER BY id";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + title.toLowerCase() + "%");
            try (ResultSet rs = statement.executeQuery()) {
                List<MovieDTO> movies = new ArrayList<>();
                while (rs.next()) {
                    movies.add(mapRow(rs));
                }
                return movies;
            }
        } catch (SQLException e) {
            throw new DataAccessException("searchByTitle movies failed", e);
        }
    }

    @Override
    public MovieDTO save(MovieDTO movie) {
        String sql = "INSERT INTO movies (title, genre, release_year) VALUES (?, ?, ?)";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, movie.getTitle());
            statement.setString(2, movie.getGenre());
            statement.setInt(3, movie.getReleaseYear());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return new MovieDTO(keys.getInt(1), movie.getTitle(), movie.getGenre(), movie.getReleaseYear());
            }
        } catch (SQLException e) {
            throw new DataAccessException("save movie failed", e);
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM movies WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("deleteById movie failed", e);
        }
    }

    private MovieDTO mapRow(ResultSet rs) throws SQLException {
        return new MovieDTO(rs.getInt("id"), rs.getString("title"), rs.getString("genre"), rs.getInt("release_year"));
    }
}
