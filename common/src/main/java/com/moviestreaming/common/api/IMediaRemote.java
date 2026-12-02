package com.moviestreaming.common.api;

import com.moviestreaming.common.exceptions.UnauthorizedException;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * Hosted by the Server JVM. Admin-facing methods create jobs; the rest are
 * called by the Media Worker JVM, which polls for work instead of consuming
 * a Kafka topic (Kafka doesn't exist yet - see the architecture plan's named
 * deviation). RMI stays on a private network per the doc, so the
 * worker-facing methods don't carry a session id - same trust boundary as
 * the rest of this inter-JVM traffic.
 */
public interface IMediaRemote extends Remote {

    MediaJobDTO createMediaJob(String sessionId, int movieId, String sourcePath)
            throws RemoteException, UnauthorizedException;

    /** Returns null if nothing is pending. */
    MediaJobDTO claimNextPendingJob() throws RemoteException;

    void reportJobCompleted(int jobId, List<StreamVariantDTO> variants) throws RemoteException;

    void reportJobFailed(int jobId, String errorMessage) throws RemoteException;

    List<StreamVariantDTO> listReadyVariants(int movieId) throws RemoteException;
}
