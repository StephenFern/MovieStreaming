package com.moviestreaming.rest.cache;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.moviestreaming.common.api.UserDTO;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

import java.util.Optional;

/**
 * Caches the resolved user for a session id, so most requests skip the RMI
 * round-trip to the Server JVM that validateSession() would otherwise need.
 *
 * <p>TTL is deliberately short (30s), not the session's real 2h lifetime -
 * that bounds how long a revoked/expired session could still read as valid
 * from the cache. Logout explicitly evicts the entry too, so the common
 * case (a user logs out) takes effect immediately; the TTL is only a
 * backstop for the less common case (an admin revokes someone elsewhere).
 *
 * <p>Fails open: if Redis is unreachable, every call behaves like a cache
 * miss - the caller falls back to the authoritative RMI check, so a cache
 * outage degrades performance, never correctness or availability.
 */
public final class SessionCache {

    private static final String KEY_PREFIX = "session:";
    private static final int TTL_SECONDS = 30;

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private SessionCache() {
    }

    public static Optional<UserDTO> get(String sessionId) {
        try (Jedis jedis = pool().getResource()) {
            String json = jedis.get(KEY_PREFIX + sessionId);
            if (json == null) {
                return Optional.empty();
            }
            return Optional.of(MAPPER.readValue(json, UserDTO.class));
        } catch (Exception redisUnavailableOrBadData) {
            return Optional.empty();
        }
    }

    public static void put(String sessionId, UserDTO user) {
        try (Jedis jedis = pool().getResource()) {
            jedis.setex(KEY_PREFIX + sessionId, TTL_SECONDS, MAPPER.writeValueAsString(user));
        } catch (Exception redisUnavailable) {
            // caching is a speed-up, not a requirement - just skip it
        }
    }

    public static void invalidate(String sessionId) {
        try (Jedis jedis = pool().getResource()) {
            jedis.del(KEY_PREFIX + sessionId);
        } catch (Exception redisUnavailable) {
            // nothing to do - the short TTL still bounds staleness
        }
    }

    private static JedisPool pool() {
        return RedisPoolFactory.pool();
    }
}
