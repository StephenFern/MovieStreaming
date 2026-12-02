package com.moviestreaming.common.api;

import com.moviestreaming.common.exceptions.UnauthorizedException;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface IAdminRemote extends Remote {

    List<ExecutorStatsDTO> listExecutors(String sessionId) throws RemoteException, UnauthorizedException;

    ExecutorStatsDTO updateExecutorConfig(String sessionId, String executorName,
            int corePoolSize, int maxPoolSize) throws RemoteException, UnauthorizedException;

    List<String> listAuditLog(String sessionId) throws RemoteException, UnauthorizedException;
}
