package com.moviestreaming.common.api;

import com.moviestreaming.common.exceptions.UnauthorizedException;

import java.rmi.Remote;
import java.rmi.RemoteException;

/** Hosted by the Streaming JVM, not the Server. Matches the architecture doc's §8 suggested shape. */
public interface IStreamingRemote extends Remote {

    PlaybackResponseDTO startPlayback(PlaybackRequestDTO request) throws RemoteException, UnauthorizedException;

    void stopPlayback(String playbackSessionId) throws RemoteException;

    PlaybackSessionResponseDTO getPlaybackSession(String playbackSessionId) throws RemoteException;
}
