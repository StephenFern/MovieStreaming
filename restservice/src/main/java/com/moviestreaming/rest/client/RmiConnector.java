package com.moviestreaming.rest.client;

import com.moviestreaming.common.api.IAdminRemote;
import com.moviestreaming.common.api.IAuthRemote;
import com.moviestreaming.common.api.IMediaRemote;
import com.moviestreaming.common.api.IServerRemote;
import com.moviestreaming.common.api.IStreamingRemote;
import com.moviestreaming.common.api.ISubscriptionRemote;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Single place that knows how to reach the Server JVM and the Streaming
 * JVM. The Server's bound stub implements every Server-hosted interface
 * (one process, one object), so a single lookup is cast to whichever
 * contract the caller needs; the Streaming JVM is a separate process with
 * its own registry/port, so it gets its own cached lookup.
 */
public final class RmiConnector {

    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 1099;
    private static final String SERVER_SERVICE_NAME = "CoreServer";

    private static final String STREAMING_HOST = "localhost";
    private static final int STREAMING_PORT = 1199;
    private static final String STREAMING_SERVICE_NAME = "StreamingServer";

    private static volatile Object cachedServerStub;
    private static volatile Object cachedStreamingStub;

    private RmiConnector() {
    }

    public static IServerRemote server() {
        return (IServerRemote) serverStub();
    }

    public static IAuthRemote auth() {
        return (IAuthRemote) serverStub();
    }

    public static IAdminRemote admin() {
        return (IAdminRemote) serverStub();
    }

    public static ISubscriptionRemote subscription() {
        return (ISubscriptionRemote) serverStub();
    }

    public static IMediaRemote media() {
        return (IMediaRemote) serverStub();
    }

    public static IStreamingRemote streaming() {
        return (IStreamingRemote) streamingStub();
    }

    /** Lets a caller force a fresh lookup after a connection failure. */
    public static void invalidate() {
        cachedServerStub = null;
        cachedStreamingStub = null;
    }

    private static Object serverStub() {
        Object stub = cachedServerStub;
        if (stub != null) {
            return stub;
        }
        synchronized (RmiConnector.class) {
            if (cachedServerStub == null) {
                cachedServerStub = lookup(SERVER_HOST, SERVER_PORT, SERVER_SERVICE_NAME);
            }
            return cachedServerStub;
        }
    }

    private static Object streamingStub() {
        Object stub = cachedStreamingStub;
        if (stub != null) {
            return stub;
        }
        synchronized (RmiConnector.class) {
            if (cachedStreamingStub == null) {
                cachedStreamingStub = lookup(STREAMING_HOST, STREAMING_PORT, STREAMING_SERVICE_NAME);
            }
            return cachedStreamingStub;
        }
    }

    private static Object lookup(String host, int port, String serviceName) {
        try {
            Registry registry = LocateRegistry.getRegistry(host, port);
            return registry.lookup(serviceName);
        } catch (Exception e) {
            throw new RuntimeException("Unable to connect to " + serviceName + " (" + host + ":" + port + ")", e);
        }
    }
}
