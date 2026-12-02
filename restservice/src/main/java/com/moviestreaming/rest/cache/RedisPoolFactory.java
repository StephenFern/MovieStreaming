package com.moviestreaming.rest.cache;

import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

/**
 * One shared Jedis connection pool for the whole Tomcat process - callers
 * borrow a connection per command, same shape as HikariCP/DataSourceFactory
 * on the Server JVM side. Host/port are overridable via system properties
 * (e.g. CATALINA_OPTS="-Dredis.host=... -Dredis.port=...") for a non-local
 * Redis/Memurai instance.
 */
public final class RedisPoolFactory {

    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 6379;
    private static final int CONNECT_TIMEOUT_MS = 500;

    private static volatile JedisPool pool;

    private RedisPoolFactory() {
    }

    public static JedisPool pool() {
        JedisPool current = pool;
        if (current != null) {
            return current;
        }
        synchronized (RedisPoolFactory.class) {
            if (pool == null) {
                pool = create();
            }
            return pool;
        }
    }

    private static JedisPool create() {
        String host = System.getProperty("redis.host", DEFAULT_HOST);
        int port = Integer.parseInt(System.getProperty("redis.port", String.valueOf(DEFAULT_PORT)));

        JedisPoolConfig config = new JedisPoolConfig();
        config.setMaxTotal(20);
        config.setMaxIdle(10);
        config.setMinIdle(2);
        config.setTestOnBorrow(true);
        config.setTestWhileIdle(true);

        return new JedisPool(config, host, port, CONNECT_TIMEOUT_MS);
    }
}
