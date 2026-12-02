package com.moviestreaming.data;

import com.moviestreaming.data.model.Session;

import java.util.Optional;

public interface SessionRepository {

    Session create(int userId, java.time.Duration ttl);

    Optional<Session> findValid(String sessionId);

    void revoke(String sessionId);
}
