package com.moviestreaming.rest.cache;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.moviestreaming.common.api.MovieDTO;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

import java.util.List;
import java.util.Optional;

/**
 * Caches the catalog browse (the hot path - everyone hits this) and
 * individual movie lookups. Movies change rarely, so this is belt-and-
 * suspenders: a 60s TTL as a backstop, plus explicit invalidation from
 * MovieResource right after any add/delete, so the catalog never shows
 * stale data for longer than one mutation's round trip.
 *
 * <p>Search results aren't cached - unbounded query cardinality makes
 * invalidation messy for not much benefit, since search is a cold path
 * compared to browsing the full list.
 *
 * <p>Fails open, same as SessionCache - a cache miss/outage just means an
 * RMI call that would have happened anyway.
 */
public final class MovieCache {

    private static final String ALL_KEY = "movies:all";
    private static final String BY_ID_PREFIX = "movie:";
    private static final int TTL_SECONDS = 60;

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private MovieCache() {
    }

    public static Optional<List<MovieDTO>> getAll() {
        try (Jedis jedis = pool().getResource()) {
            String json = jedis.get(ALL_KEY);
            if (json == null) {
                return Optional.empty();
            }
            return Optional.of(MAPPER.readValue(json, MAPPER.getTypeFactory().constructCollectionType(List.class, MovieDTO.class)));
        } catch (Exception redisUnavailableOrBadData) {
            return Optional.empty();
        }
    }

    public static void putAll(List<MovieDTO> movies) {
        try (Jedis jedis = pool().getResource()) {
            jedis.setex(ALL_KEY, TTL_SECONDS, MAPPER.writeValueAsString(movies));
        } catch (Exception redisUnavailable) {
            // skip caching this round
        }
    }

    public static Optional<MovieDTO> getById(int id) {
        try (Jedis jedis = pool().getResource()) {
            String json = jedis.get(BY_ID_PREFIX + id);
            if (json == null) {
                return Optional.empty();
            }
            return Optional.of(MAPPER.readValue(json, MovieDTO.class));
        } catch (Exception redisUnavailableOrBadData) {
            return Optional.empty();
        }
    }

    public static void putById(MovieDTO movie) {
        try (Jedis jedis = pool().getResource()) {
            jedis.setex(BY_ID_PREFIX + movie.getId(), TTL_SECONDS, MAPPER.writeValueAsString(movie));
        } catch (Exception redisUnavailable) {
            // skip caching this round
        }
    }

    /** Called after any add/delete - the list changed, so the cached snapshot is stale regardless of its TTL. */
    public static void invalidateAll() {
        try (Jedis jedis = pool().getResource()) {
            jedis.del(ALL_KEY);
        } catch (Exception redisUnavailable) {
            // the 60s TTL still bounds staleness
        }
    }

    public static void invalidateById(int id) {
        try (Jedis jedis = pool().getResource()) {
            jedis.del(BY_ID_PREFIX + id);
        } catch (Exception redisUnavailable) {
            // the 60s TTL still bounds staleness
        }
    }

    private static JedisPool pool() {
        return RedisPoolFactory.pool();
    }
}
