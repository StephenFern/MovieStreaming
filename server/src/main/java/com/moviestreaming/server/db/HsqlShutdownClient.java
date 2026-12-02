package com.moviestreaming.server.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

/**
 * Stops HSQLDB server mode cleanly via the documented SQL SHUTDOWN command,
 * instead of killing the process - a forceful kill is exactly how the stale
 * .lck file problem happened before. Safe to run any time; if the server
 * isn't up, it just reports that and exits.
 */
public class HsqlShutdownClient {

    private static final String DEFAULT_URL = "jdbc:hsqldb:hsql://localhost:9001/moviestreaming";

    public static void main(String[] args) {
        String url = System.getProperty("db.url", DEFAULT_URL);
        try (Connection connection = DriverManager.getConnection(url, "SA", "");
                Statement statement = connection.createStatement()) {
            statement.execute("SHUTDOWN");
            System.out.println("HSQLDB server mode shut down cleanly.");
        } catch (Exception e) {
            System.out.println("Could not reach HSQLDB server mode at " + url + " - already stopped? (" + e.getMessage() + ")");
        }
    }
}
