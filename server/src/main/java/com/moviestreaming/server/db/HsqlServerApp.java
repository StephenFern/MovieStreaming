package com.moviestreaming.server.db;

import org.hsqldb.server.Server;

import java.io.PrintWriter;

/**
 * Runs HSQLDB in server mode so more than one process can safely use
 * resource/db/moviestreaming at once (ServerApp as a client, plus DBeaver
 * or any other tool) - file mode only ever allows one process to open the
 * database directly. Start this first; ServerApp and DBeaver then connect
 * to it via jdbc:hsqldb:hsql://localhost:9001/moviestreaming instead of
 * jdbc:hsqldb:file:...
 */
public class HsqlServerApp {

    private static final String DEFAULT_DB_PATH = "resource/db/moviestreaming";
    private static final String DATABASE_ALIAS = "moviestreaming";
    private static final int PORT = 9001;

    public static void main(String[] args) {
        String dbPath = System.getProperty("db.path", DEFAULT_DB_PATH);

        Server server = new Server();
        server.setDatabaseName(0, DATABASE_ALIAS);
        server.setDatabasePath(0, "file:" + dbPath);
        server.setPort(PORT);
        server.setSilent(false);
        server.setTrace(false);
        server.setLogWriter(new PrintWriter(System.out));
        server.setErrWriter(new PrintWriter(System.err));

        server.start();

        System.out.println("HSQLDB server mode listening on port " + PORT
                + ", database alias '" + DATABASE_ALIAS + "' -> " + dbPath);
        System.out.println("Clients connect via jdbc:hsqldb:hsql://localhost:" + PORT + "/" + DATABASE_ALIAS);
    }
}
