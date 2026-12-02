package com.moviestreaming.common.api;

import com.moviestreaming.common.exceptions.UnauthorizedException;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Hosted by the Server JVM, called synchronously by the Streaming JVM for
 * every new playback - the one authoritative entitlement check (session,
 * active subscription, at least one READY variant). Not a signed/expiring
 * guarantee once returned - see the architecture plan's noted limitation.
 */
public interface IPlaybackAuthorizationRemote extends Remote {

    PlaybackAuthorizationDTO authorize(String userSessionId, int movieId) throws RemoteException, UnauthorizedException;
}
