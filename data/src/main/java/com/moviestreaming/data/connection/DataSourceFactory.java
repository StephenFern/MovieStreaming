package com.moviestreaming.data.connection;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;

/**
 * One shared HikariCP pool per Server JVM - repositories borrow connections
 * from it, never create their own. Returns the plain {@link DataSource}
 * interface so Hikari stays an implementation detail of this module - callers
 * (e.g. {@code server}) never need HikariCP on their own compile classpath.
 */
public final class DataSourceFactory {

    private DataSourceFactory() {
    }

    public static DataSource create(String jdbcUrl) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(jdbcUrl);
        config.setUsername("SA");
        config.setPassword("");
        config.setMaximumPoolSize(10);
        config.setPoolName("moviestreaming-pool");
        // Default is 30s - too slow for a startup retry loop to fail fast on,
        // and more generous than this app's scale needs for normal queries.
        config.setConnectionTimeout(5000);
        // Without this, Hikari tries to open a connection inside this very
        // constructor and throws immediately if the DB isn't reachable yet -
        // defer that to first real use so a caller can retry against the
        // returned DataSource instead of never getting one at all.
        config.setInitializationFailTimeout(-1);
        return new HikariDataSource(config);
    }
}
