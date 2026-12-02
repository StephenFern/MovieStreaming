package com.moviestreaming.streaming.client;

import com.moviestreaming.common.api.IPlaybackAuthorizationRemote;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/** Small, module-local RMI lookup to the Server JVM - same shape as restservice's RmiConnector, not shared as a new module. */
public final class ServerConnector {

    private static final String HOST = "localhost";
    private static final int PORT = 1099;
    private static final String SERVICE_NAME = "CoreServer";

    private static volatile Object cachedStub;

    private ServerConnector() {
    }

    public static IPlaybackAuthorizationRemote playbackAuthorization() {
        return (IPlaybackAuthorizationRemote) stub();
    }

    private static Object stub() {
        Object stub = cachedStub;
        if (stub != null) {
            return stub;
        }
        synchronized (ServerConnector.class) {
            if (cachedStub == null) {
                cachedStub = lookup();
            }
            return cachedStub;
        }
    }

    private static Object lookup() {
        try {
            Registry registry = LocateRegistry.getRegistry(HOST, PORT);
            return registry.lookup(SERVICE_NAME);
        } catch (Exception e) {
            throw new RuntimeException("Unable to connect to the Server JVM (" + HOST + ":" + PORT + ")", e);
        }
    }
}
