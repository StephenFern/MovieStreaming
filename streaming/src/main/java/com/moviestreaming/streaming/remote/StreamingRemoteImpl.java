package com.moviestreaming.streaming.remote;

import com.moviestreaming.common.api.IStreamingRemote;
import com.moviestreaming.common.api.PlaybackAuthorizationDTO;
import com.moviestreaming.common.api.PlaybackRequestDTO;
import com.moviestreaming.common.api.PlaybackResponseDTO;
import com.moviestreaming.common.api.PlaybackSessionResponseDTO;
import com.moviestreaming.common.exceptions.UnauthorizedException;
import com.moviestreaming.streaming.client.ServerConnector;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Coordinates playback: the authoritative entitlement check always happens
 * on the Server JVM first (synchronous RMI, per the architecture doc) -
 * this class never decides entitlement itself, only resolves the URL once
 * Server has said yes. Session bookkeeping here is in-memory and
 * process-local - legitimate, since the Streaming JVM must not touch a
 * database.
 */
public class StreamingRemoteImpl extends UnicastRemoteObject implements IStreamingRemote {

    private static final long serialVersionUID = 1L;

    private final String mediaOriginBaseUrl;
    private final Map<String, Integer> activeSessions = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();

    public StreamingRemoteImpl(String mediaOriginBaseUrl) throws RemoteException {
        this.mediaOriginBaseUrl = mediaOriginBaseUrl;
    }

    @Override
    public PlaybackResponseDTO startPlayback(PlaybackRequestDTO request) throws RemoteException, UnauthorizedException {
        PlaybackAuthorizationDTO authorization = ServerConnector.playbackAuthorization()
                .authorize(request.getUserSessionId(), request.getMovieId());

        String playbackSessionId = newSessionId();
        activeSessions.put(playbackSessionId, request.getMovieId());

        String manifestUrl = mediaOriginBaseUrl + "/" + authorization.getMasterManifestKey();
        return new PlaybackResponseDTO(playbackSessionId, manifestUrl);
    }

    @Override
    public void stopPlayback(String playbackSessionId) throws RemoteException {
        activeSessions.remove(playbackSessionId);
    }

    @Override
    public PlaybackSessionResponseDTO getPlaybackSession(String playbackSessionId) throws RemoteException {
        Integer movieId = activeSessions.get(playbackSessionId);
        if (movieId == null) {
            return new PlaybackSessionResponseDTO(playbackSessionId, -1, "NOT_FOUND");
        }
        return new PlaybackSessionResponseDTO(playbackSessionId, movieId, "ACTIVE");
    }

    private String newSessionId() {
        byte[] bytes = new byte[24];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
