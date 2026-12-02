package com.moviestreaming.server;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** In-memory admin action log (stub for the real admin_audit_logs table once persistence exists). */
public class AuditLog {

    private static final int MAX_ENTRIES = 500;

    private final List<String> entries = new CopyOnWriteArrayList<>();

    public void record(String adminEmail, String action, String detail) {
        entries.add(Instant.now() + " | " + adminEmail + " | " + action + " | " + detail);
        while (entries.size() > MAX_ENTRIES) {
            entries.remove(0);
        }
    }

    public List<String> entries() {
        return Collections.unmodifiableList(entries);
    }
}
