package com.moviestreaming.data.transaction;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Runs a block of work on one borrowed connection, committed or rolled back
 * as a unit. Used where a repository call needs to span more than one
 * statement atomically - e.g. approving a payment request and activating a
 * subscription in the same transaction.
 */
public final class TransactionRunner {

    private TransactionRunner() {
    }

    @FunctionalInterface
    public interface Work<T> {
        T run(Connection connection) throws SQLException;
    }

    public static <T> T runInTransaction(DataSource dataSource, Work<T> work) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try {
                T result = work.run(connection);
                connection.commit();
                return result;
            } catch (Exception e) {
                connection.rollback();
                if (e instanceof SQLException sqlException) {
                    throw sqlException;
                }
                if (e instanceof RuntimeException runtimeException) {
                    throw runtimeException;
                }
                throw new IllegalStateException(e);
            }
        }
    }
}
