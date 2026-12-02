package com.moviestreaming.core.subscription;

import com.moviestreaming.common.api.PaymentRequestDTO;
import com.moviestreaming.common.api.PlanDTO;
import com.moviestreaming.common.api.SubscriptionDTO;
import com.moviestreaming.data.PaymentRequestRepository;
import com.moviestreaming.data.PlanRepository;
import com.moviestreaming.data.SubscriptionRepository;
import com.moviestreaming.data.model.Plan;
import com.moviestreaming.data.model.PaymentRequest;
import com.moviestreaming.data.model.Subscription;
import com.moviestreaming.data.transaction.TransactionRunner;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

public class SubscriptionService {

    private final PlanRepository planRepository;
    private final PaymentRequestRepository paymentRequestRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final DataSource dataSource;

    public SubscriptionService(PlanRepository planRepository, PaymentRequestRepository paymentRequestRepository,
            SubscriptionRepository subscriptionRepository, DataSource dataSource) {
        this.planRepository = planRepository;
        this.paymentRequestRepository = paymentRequestRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.dataSource = dataSource;
    }

    public List<PlanDTO> listPlans() {
        return planRepository.findAllActive().stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<PlanDTO> listAllPlans() {
        return planRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public PlanDTO createPlan(PlanDTO plan) {
        Plan created = planRepository.insert(new Plan(0, plan.getName(), plan.getPrice(), plan.getBillingPeriod(),
                plan.getMaxResolution(), plan.getMaxDevices(), true));
        return toDto(created);
    }

    public PlanDTO updatePlan(int planId, PlanDTO plan) {
        requirePlan(planId);
        Plan updated = planRepository.update(planId, new Plan(planId, plan.getName(), plan.getPrice(),
                plan.getBillingPeriod(), plan.getMaxResolution(), plan.getMaxDevices(), plan.isActive()));
        return toDto(updated);
    }

    public void deactivatePlan(int planId) {
        requirePlan(planId);
        planRepository.deactivate(planId);
    }

    public PaymentRequestDTO submitPaymentRequest(int userId, int planId, String referenceNote) {
        requirePlan(planId);
        return toDto(paymentRequestRepository.insert(userId, planId, referenceNote));
    }

    public List<PaymentRequestDTO> listMyPaymentRequests(int userId) {
        return paymentRequestRepository.findByUser(userId).stream().map(this::toDto).collect(Collectors.toList());
    }

    public SubscriptionDTO getMySubscription(int userId) {
        return subscriptionRepository.findActiveByUser(userId).map(this::toDto).orElse(null);
    }

    public List<PaymentRequestDTO> listPendingPaymentRequests() {
        return paymentRequestRepository.findPending().stream().map(this::toDto).collect(Collectors.toList());
    }

    public void rejectPaymentRequest(int requestId, int reviewerId, String reason) {
        paymentRequestRepository.reject(requestId, reviewerId, reason);
    }

    /**
     * Approves the request and activates the subscription atomically: both
     * writes commit together or neither does. The price is captured from the
     * plan's price *right now* - a later plan price edit never changes what
     * an already-activated subscriber pays.
     */
    public SubscriptionDTO approvePaymentRequest(int requestId, int reviewerId) {
        try {
            return TransactionRunner.runInTransaction(dataSource, connection -> {
                PaymentRequest request = paymentRequestRepository.findByIdForUpdate(connection, requestId)
                        .orElseThrow(() -> new IllegalArgumentException("Payment request " + requestId + " not found"));
                if (!"PENDING_REVIEW".equals(request.getStatus())) {
                    throw new IllegalStateException("Payment request " + requestId + " is not pending review");
                }
                Plan plan = planRepository.findById(connection, request.getPlanId())
                        .orElseThrow(() -> new IllegalStateException("Plan " + request.getPlanId() + " no longer exists"));

                paymentRequestRepository.markApproved(connection, requestId, reviewerId);
                subscriptionRepository.deactivateActiveForUser(connection, request.getUserId());

                Instant start = Instant.now();
                Instant end = addBillingPeriod(start, plan.getBillingPeriod());
                Subscription subscription = subscriptionRepository.create(connection, request.getUserId(),
                        plan.getId(), plan.getName(), plan.getPrice(), start, end);
                return toDto(subscription);
            });
        } catch (SQLException e) {
            throw new IllegalStateException("Approving payment request " + requestId + " failed", e);
        }
    }

    private Instant addBillingPeriod(Instant start, String billingPeriod) {
        long days = "YEARLY".equals(billingPeriod) ? 365 : 30;
        return start.plus(Duration.ofDays(days));
    }

    private void requirePlan(int planId) {
        planRepository.findById(planId).orElseThrow(() -> new IllegalArgumentException("Plan " + planId + " not found"));
    }

    private PlanDTO toDto(Plan plan) {
        return new PlanDTO(plan.getId(), plan.getName(), plan.getPrice(), plan.getBillingPeriod(),
                plan.getMaxResolution(), plan.getMaxDevices(), plan.isActive());
    }

    private PaymentRequestDTO toDto(PaymentRequest request) {
        return new PaymentRequestDTO(request.getId(), request.getUserId(), request.getUserEmail(),
                request.getPlanId(), request.getPlanName(), request.getStatus(), request.getReferenceNote(),
                request.getCreatedAt(), request.getReviewedAt(), request.getRejectReason());
    }

    private SubscriptionDTO toDto(Subscription subscription) {
        return new SubscriptionDTO(subscription.getId(), subscription.getUserId(), subscription.getPlanId(),
                subscription.getPlanName(), subscription.getPriceAtActivation(), subscription.getStatus(),
                subscription.getStartDate(), subscription.getEndDate());
    }
}
