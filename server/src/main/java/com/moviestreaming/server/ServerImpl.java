package com.moviestreaming.server;

import com.moviestreaming.common.api.ExecutorStatsDTO;
import com.moviestreaming.common.api.IAdminRemote;
import com.moviestreaming.common.api.IAuthRemote;
import com.moviestreaming.common.api.IMediaRemote;
import com.moviestreaming.common.api.IPlaybackAuthorizationRemote;
import com.moviestreaming.common.api.ISubscriptionRemote;
import com.moviestreaming.common.api.IServerRemote;
import com.moviestreaming.common.api.LoginResultDTO;
import com.moviestreaming.common.api.MediaJobDTO;
import com.moviestreaming.common.api.MovieDTO;
import com.moviestreaming.common.api.PaymentInstructionsDTO;
import com.moviestreaming.common.api.PaymentRequestDTO;
import com.moviestreaming.common.api.PlanDTO;
import com.moviestreaming.common.api.PlaybackAuthorizationDTO;
import com.moviestreaming.common.api.StreamVariantDTO;
import com.moviestreaming.common.api.SubscriptionDTO;
import com.moviestreaming.common.api.UserDTO;
import com.moviestreaming.common.exceptions.InvalidCredentialsException;
import com.moviestreaming.common.exceptions.UnauthorizedException;
import com.moviestreaming.core.MovieService;
import com.moviestreaming.core.auth.AccessDeniedException;
import com.moviestreaming.core.auth.AuthService;
import com.moviestreaming.core.auth.AuthenticationException;
import com.moviestreaming.core.media.MediaService;
import com.moviestreaming.core.playback.PlaybackAuthorizationService;
import com.moviestreaming.core.subscription.SubscriptionService;
import com.moviestreaming.server.config.ExecutorRegistry;
import com.moviestreaming.server.config.PaymentConfig;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import java.util.concurrent.Callable;

public class ServerImpl extends UnicastRemoteObject
        implements IServerRemote, IAuthRemote, IAdminRemote, ISubscriptionRemote,
        IPlaybackAuthorizationRemote, IMediaRemote {

    private static final long serialVersionUID = 1L;
    private static final long CALL_TIMEOUT_SECONDS = 10;

    private final MovieService movieService;
    private final AuthService authService;
    private final SubscriptionService subscriptionService;
    private final MediaService mediaService;
    private final PlaybackAuthorizationService playbackAuthorizationService;
    private final PaymentConfig paymentConfig;
    private final ExecutorRegistry executorRegistry;
    private final AuditLog auditLog;

    public ServerImpl(MovieService movieService, AuthService authService, SubscriptionService subscriptionService,
            MediaService mediaService, PlaybackAuthorizationService playbackAuthorizationService,
            PaymentConfig paymentConfig, ExecutorRegistry executorRegistry, AuditLog auditLog) throws RemoteException {
        this.movieService = movieService;
        this.authService = authService;
        this.subscriptionService = subscriptionService;
        this.mediaService = mediaService;
        this.playbackAuthorizationService = playbackAuthorizationService;
        this.paymentConfig = paymentConfig;
        this.executorRegistry = executorRegistry;
        this.auditLog = auditLog;
    }

    // ---- IServerRemote (catalog) ----

    @Override
    public List<MovieDTO> getAllMovies() throws RemoteException {
        return onMovieExecutor(movieService::getAllMovies);
    }

    @Override
    public MovieDTO getMovieById(int id) throws RemoteException {
        return onMovieExecutor(() -> movieService.getMovieById(id));
    }

    @Override
    public List<MovieDTO> searchMovies(String title) throws RemoteException {
        return onMovieExecutor(() -> movieService.searchMovies(title));
    }

    @Override
    public MovieDTO addMovie(String sessionId, MovieDTO movie) throws RemoteException, UnauthorizedException {
        UserDTO admin = requireAdmin(sessionId);
        MovieDTO saved = onMovieExecutor(() -> movieService.addMovie(movie));
        auditLog.record(admin.getEmail(), "ADD_MOVIE", String.valueOf(saved.getId()));
        return saved;
    }

    @Override
    public boolean deleteMovie(String sessionId, int id) throws RemoteException, UnauthorizedException {
        UserDTO admin = requireAdmin(sessionId);
        boolean deleted = onMovieExecutor(() -> movieService.deleteMovie(id));
        auditLog.record(admin.getEmail(), "DELETE_MOVIE", String.valueOf(id));
        return deleted;
    }

    // ---- IAuthRemote ----

    @Override
    public UserDTO register(String email, String password) throws RemoteException, InvalidCredentialsException {
        try {
            return runOn("auth-executor", () -> authService.register(email, password));
        } catch (AuthenticationException e) {
            throw new InvalidCredentialsException(e.getMessage());
        }
    }

    @Override
    public LoginResultDTO login(String email, String password) throws RemoteException, InvalidCredentialsException {
        try {
            return runOn("auth-executor", () -> authService.login(email, password));
        } catch (AuthenticationException e) {
            throw new InvalidCredentialsException(e.getMessage());
        }
    }

    @Override
    public void logout(String sessionId) throws RemoteException {
        onAuthExecutorVoid(() -> authService.logout(sessionId));
    }

    @Override
    public UserDTO validateSession(String sessionId) throws RemoteException, UnauthorizedException {
        try {
            return runOn("auth-executor", () -> authService.validateSession(sessionId));
        } catch (AccessDeniedException e) {
            throw new UnauthorizedException(e.getMessage());
        }
    }

    // ---- IAdminRemote ----

    @Override
    public List<ExecutorStatsDTO> listExecutors(String sessionId) throws RemoteException, UnauthorizedException {
        requireAdmin(sessionId);
        return executorRegistry.listStats();
    }

    @Override
    public ExecutorStatsDTO updateExecutorConfig(String sessionId, String executorName,
            int corePoolSize, int maxPoolSize) throws RemoteException, UnauthorizedException {
        UserDTO admin = requireAdmin(sessionId);
        ExecutorStatsDTO result;
        try {
            result = executorRegistry.updateConfig(executorName, corePoolSize, maxPoolSize);
        } catch (IllegalArgumentException e) {
            throw new RemoteException(e.getMessage(), e);
        }
        auditLog.record(admin.getEmail(), "UPDATE_EXECUTOR",
                executorName + " -> core=" + result.getCorePoolSize() + " max=" + result.getMaxPoolSize());
        return result;
    }

    @Override
    public List<String> listAuditLog(String sessionId) throws RemoteException, UnauthorizedException {
        requireAdmin(sessionId);
        return auditLog.entries();
    }

    // ---- ISubscriptionRemote ----

    @Override
    public List<PlanDTO> listPlans() throws RemoteException {
        return onSubscriptionExecutor(subscriptionService::listPlans);
    }

    @Override
    public List<PlanDTO> listAllPlansForAdmin(String sessionId) throws RemoteException, UnauthorizedException {
        requireAdmin(sessionId);
        return onSubscriptionExecutor(subscriptionService::listAllPlans);
    }

    @Override
    public PlanDTO createPlan(String sessionId, PlanDTO plan) throws RemoteException, UnauthorizedException {
        UserDTO admin = requireAdmin(sessionId);
        PlanDTO created = onSubscriptionExecutor(() -> subscriptionService.createPlan(plan));
        auditLog.record(admin.getEmail(), "PLAN_CREATE", created.getName());
        return created;
    }

    @Override
    public PlanDTO updatePlan(String sessionId, int planId, PlanDTO plan) throws RemoteException, UnauthorizedException {
        UserDTO admin = requireAdmin(sessionId);
        PlanDTO updated = onSubscriptionExecutor(() -> subscriptionService.updatePlan(planId, plan));
        auditLog.record(admin.getEmail(), "PLAN_UPDATE", updated.getName());
        return updated;
    }

    @Override
    public void deactivatePlan(String sessionId, int planId) throws RemoteException, UnauthorizedException {
        UserDTO admin = requireAdmin(sessionId);
        onSubscriptionExecutor(() -> {
            subscriptionService.deactivatePlan(planId);
            return null;
        });
        auditLog.record(admin.getEmail(), "PLAN_DEACTIVATE", String.valueOf(planId));
    }

    @Override
    public PaymentInstructionsDTO getPaymentInstructions() throws RemoteException {
        return new PaymentInstructionsDTO(paymentConfig.getUpiVpa(), paymentConfig.getDisplayName(), paymentConfig.getNote());
    }

    @Override
    public PaymentRequestDTO submitPaymentRequest(String sessionId, int planId, String referenceNote)
            throws RemoteException, UnauthorizedException {
        UserDTO user = requireLoggedIn(sessionId);
        return onSubscriptionExecutor(() -> subscriptionService.submitPaymentRequest(user.getId(), planId, referenceNote));
    }

    @Override
    public List<PaymentRequestDTO> listMyPaymentRequests(String sessionId) throws RemoteException, UnauthorizedException {
        UserDTO user = requireLoggedIn(sessionId);
        return onSubscriptionExecutor(() -> subscriptionService.listMyPaymentRequests(user.getId()));
    }

    @Override
    public SubscriptionDTO getMySubscription(String sessionId) throws RemoteException, UnauthorizedException {
        UserDTO user = requireLoggedIn(sessionId);
        return onSubscriptionExecutor(() -> subscriptionService.getMySubscription(user.getId()));
    }

    @Override
    public List<PaymentRequestDTO> listPendingPaymentRequests(String sessionId) throws RemoteException, UnauthorizedException {
        requireAdmin(sessionId);
        return onSubscriptionExecutor(subscriptionService::listPendingPaymentRequests);
    }

    @Override
    public SubscriptionDTO approvePaymentRequest(String sessionId, int requestId) throws RemoteException, UnauthorizedException {
        UserDTO admin = requireAdmin(sessionId);
        SubscriptionDTO activated = onSubscriptionExecutor(() -> subscriptionService.approvePaymentRequest(requestId, admin.getId()));
        auditLog.record(admin.getEmail(), "PAYMENT_REQUEST_APPROVED", "request=" + requestId + " subscription=" + activated.getId());
        return activated;
    }

    @Override
    public void rejectPaymentRequest(String sessionId, int requestId, String reason) throws RemoteException, UnauthorizedException {
        UserDTO admin = requireAdmin(sessionId);
        onSubscriptionExecutor(() -> {
            subscriptionService.rejectPaymentRequest(requestId, admin.getId(), reason);
            return null;
        });
        auditLog.record(admin.getEmail(), "PAYMENT_REQUEST_REJECTED", "request=" + requestId + " reason=" + reason);
    }

    // ---- IPlaybackAuthorizationRemote (called by the Streaming JVM) ----

    @Override
    public PlaybackAuthorizationDTO authorize(String userSessionId, int movieId)
            throws RemoteException, UnauthorizedException {
        UserDTO user = requireLoggedIn(userSessionId);
        try {
            return executorRegistry.runOn("media-executor",
                    () -> playbackAuthorizationService.authorize(user.getId(), movieId), CALL_TIMEOUT_SECONDS);
        } catch (AccessDeniedException e) {
            throw new UnauthorizedException(e.getMessage());
        } catch (RemoteException e) {
            throw e;
        } catch (Exception e) {
            throw new RemoteException(e.getMessage() != null ? e.getMessage() : "Call to media-executor failed", e);
        }
    }

    // ---- IMediaRemote ----

    @Override
    public MediaJobDTO createMediaJob(String sessionId, int movieId, String sourcePath)
            throws RemoteException, UnauthorizedException {
        UserDTO admin = requireAdmin(sessionId);
        MediaJobDTO job = onMediaExecutor(() -> mediaService.createMediaJob(movieId, sourcePath));
        auditLog.record(admin.getEmail(), "CREATE_MEDIA_JOB", "movie=" + movieId + " job=" + job.getId());
        return job;
    }

    @Override
    public MediaJobDTO claimNextPendingJob() throws RemoteException {
        return onMediaExecutor(mediaService::claimNextPendingJob);
    }

    @Override
    public void reportJobCompleted(int jobId, List<StreamVariantDTO> variants) throws RemoteException {
        onMediaExecutor(() -> {
            mediaService.reportJobCompleted(jobId, variants);
            return null;
        });
    }

    @Override
    public void reportJobFailed(int jobId, String errorMessage) throws RemoteException {
        onMediaExecutor(() -> {
            mediaService.reportJobFailed(jobId, errorMessage);
            return null;
        });
    }

    @Override
    public List<StreamVariantDTO> listReadyVariants(int movieId) throws RemoteException {
        return onMediaExecutor(() -> mediaService.listReadyVariants(movieId));
    }

    // ---- helpers ----

    private <T> T onMediaExecutor(Callable<T> task) throws RemoteException {
        try {
            return executorRegistry.runOn("media-executor", task, CALL_TIMEOUT_SECONDS);
        } catch (RemoteException e) {
            throw e;
        } catch (Exception e) {
            throw new RemoteException(e.getMessage() != null ? e.getMessage() : "Call to media-executor failed", e);
        }
    }

    /** Validates the session for any logged-in user (no role check) - used by self-service subscription calls. */
    private UserDTO requireLoggedIn(String sessionId) throws RemoteException, UnauthorizedException {
        return validateSession(sessionId);
    }

    /** Business-rule failures (plan not found, request not pending review, ...) become a plain RemoteException with the original message - same pattern as updateExecutorConfig's IllegalArgumentException handling. */
    private <T> T onSubscriptionExecutor(Callable<T> task) throws RemoteException {
        try {
            return executorRegistry.runOn("subscription-executor", task, CALL_TIMEOUT_SECONDS);
        } catch (RemoteException e) {
            throw e;
        } catch (Exception e) {
            throw new RemoteException(e.getMessage() != null ? e.getMessage() : "Call to subscription-executor failed", e);
        }
    }

    /** Validates the session and the ADMIN role, converting a failure into the one checked exception admin-only calls declare. */
    private UserDTO requireAdmin(String sessionId) throws RemoteException, UnauthorizedException {
        try {
            return runOn("auth-executor", () -> authService.requireRole(sessionId, AuthService.ROLE_ADMIN));
        } catch (AccessDeniedException e) {
            throw new UnauthorizedException(e.getMessage());
        }
    }

    private <T> T onMovieExecutor(Callable<T> task) throws RemoteException {
        try {
            return executorRegistry.runOn("movie-executor", task, CALL_TIMEOUT_SECONDS);
        } catch (RemoteException e) {
            throw e;
        } catch (Exception e) {
            throw new RemoteException("Call to movie-executor failed", e);
        }
    }

    private void onAuthExecutorVoid(Runnable task) throws RemoteException {
        onAuthExecutorHelper(() -> {
            task.run();
            return null;
        });
    }

    /** Runs on auth-executor, surfacing only AuthenticationException/AccessDeniedException to the caller untouched. */
    private <T> T onAuthExecutorHelper(Callable<T> task) throws RemoteException {
        try {
            return executorRegistry.runOn("auth-executor", task, CALL_TIMEOUT_SECONDS);
        } catch (RemoteException e) {
            throw e;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RemoteException("Call to auth-executor failed", e);
        }
    }

    /**
     * Runs on the named executor; AuthenticationException/AccessDeniedException propagate as-is for the
     * caller to translate into the matching checked RMI exception, everything else becomes RemoteException.
     */
    private <T> T runOn(String executorName, Callable<T> task)
            throws RemoteException, AuthenticationException, AccessDeniedException {
        try {
            return executorRegistry.runOn(executorName, task, CALL_TIMEOUT_SECONDS);
        } catch (AuthenticationException | AccessDeniedException | RemoteException e) {
            throw e;
        } catch (Exception e) {
            throw new RemoteException("Call to " + executorName + " failed", e);
        }
    }
}
