package com.firstclub.membership.service;

import com.firstclub.membership.dto.request.ModifySubscriptionRequest;
import com.firstclub.membership.dto.request.SubscribeRequest;
import com.firstclub.membership.dto.response.SubscriptionResponse;
import com.firstclub.membership.entity.*;
import com.firstclub.membership.enums.ActionSource;
import com.firstclub.membership.enums.SubscriptionAction;
import com.firstclub.membership.enums.SubscriptionStatus;
import com.firstclub.membership.enums.UpgradeSource;
import com.firstclub.membership.repository.*;
import com.firstclub.membership.exception.InvalidOperationException;
import com.firstclub.membership.exception.SubscriptionNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionService {

    private final UserSubscriptionRepository subscriptionRepository;
    private final AppUserRepository userRepository;
    private final MembershipTierRepository tierRepository;
    private final TierPricingRepository pricingRepository;
    private final SubscriptionAuditLogRepository auditLogRepository;
    private final TierEligibilityRepository eligibilityRepository;
    private final ProrataCalculator prorataCalculator;

    @Transactional
    public SubscriptionResponse subscribe(SubscribeRequest request) {
        if (request.getIdempotencyKey() != null) {
            Optional<SubscriptionAuditLog> existing = auditLogRepository.findByIdempotencyKey(request.getIdempotencyKey());
            if (existing.isPresent()) return mapToResponse(existing.get().getSubscription());
        }

        if (subscriptionRepository.findByUserUserIdAndStatus(request.getUserId(), SubscriptionStatus.ACTIVE).isPresent()) {
            throw new InvalidOperationException("User already has an active subscription");
        }

        AppUser user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new InvalidOperationException("User not found"));
        TierPricing pricing = pricingRepository.findByTierTierIdAndDurationDurationId(request.getTierId(), request.getDurationId())
                .orElseThrow(() -> new InvalidOperationException("Pricing not found"));

        UserSubscription subscription = UserSubscription.builder()
                .user(user).tier(pricing.getTier()).pricing(pricing).status(SubscriptionStatus.ACTIVE)
                .startDate(LocalDate.now()).expiryDate(LocalDate.now().plusDays(pricing.getDuration().getDurationDays()))
                .autoRenew(request.getAutoRenew()).upgradeSource(UpgradeSource.PAID).build();

        subscription = subscriptionRepository.save(subscription);
        createAuditLog(subscription, SubscriptionAction.CREATED, null, pricing.getTier().getTierId(),
                ActionSource.USER_INITIATED, pricing.getPrice(), "CHARGE", request.getIdempotencyKey());

        log.info("Created subscription {} for user {}", subscription.getSubscriptionId(), user.getUserId());
        return mapToResponse(subscription);
    }

    @Transactional
    @Retryable(retryFor = OptimisticLockingFailureException.class, maxAttempts = 3, backoff = @Backoff(delay = 100, multiplier = 2))
    public SubscriptionResponse modifySubscription(Long userId, ModifySubscriptionRequest request) {
        UserSubscription subscription = subscriptionRepository.findByUserUserIdAndStatus(userId, SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> new SubscriptionNotFoundException("No active subscription found"));

        return switch (request.getAction()) {
            case TIER_UPGRADED -> handleUpgrade(subscription, request);
            case TIER_DOWNGRADED -> handleDowngrade(subscription, request);
            case CANCELLED -> handleCancellation(subscription, request);
            default -> throw new InvalidOperationException("Invalid action: " + request.getAction());
        };
    }

    private SubscriptionResponse handleUpgrade(UserSubscription subscription, ModifySubscriptionRequest request) {
        MembershipTier currentTier = subscription.getTier();
        MembershipTier newTier = tierRepository.findById(request.getTargetTierId())
                .orElseThrow(() -> new InvalidOperationException("Target tier not found"));

        if (newTier.getPriority() <= currentTier.getPriority()) {
            throw new InvalidOperationException("Target tier must be higher for upgrade");
        }

        if (request.getUpgradeSource() == UpgradeSource.EARNED) {
            TierEligibility eligibility = eligibilityRepository
                    .findByUserUserIdAndTierTierIdAndIsActivatedFalse(subscription.getUser().getUserId(), request.getTargetTierId())
                    .orElseThrow(() -> new InvalidOperationException("No earned eligibility for this tier"));
            eligibility.setIsActivated(true);
            eligibility.setActivatedAt(LocalDateTime.now());
            eligibilityRepository.save(eligibility);
        }

        BigDecimal proratedAmount = BigDecimal.ZERO;
        if (request.getUpgradeSource() == UpgradeSource.PAID) {
            TierPricing newPricing = pricingRepository.findByTierTierIdAndDurationDurationId(
                    newTier.getTierId(), subscription.getPricing().getDuration().getDurationId())
                    .orElseThrow(() -> new InvalidOperationException("Pricing not found"));
            proratedAmount = prorataCalculator.calculateProratedAmount(
                    subscription.getPricing().getPrice(), newPricing.getPrice(),
                    LocalDate.now(), subscription.getExpiryDate(),
                    subscription.getPricing().getDuration().getDurationDays());
        }

        Long previousTierId = currentTier.getTierId();
        subscription.setTier(newTier);
        subscription.setUpgradeSource(request.getUpgradeSource());
        subscription = subscriptionRepository.save(subscription);

        createAuditLog(subscription, SubscriptionAction.TIER_UPGRADED, previousTierId, newTier.getTierId(),
                request.getUpgradeSource() == UpgradeSource.EARNED ? ActionSource.EARNED : ActionSource.USER_INITIATED,
                proratedAmount, proratedAmount.compareTo(BigDecimal.ZERO) > 0 ? "CHARGE" : null, request.getIdempotencyKey());

        return mapToResponse(subscription);
    }

    private SubscriptionResponse handleDowngrade(UserSubscription subscription, ModifySubscriptionRequest request) {
        MembershipTier currentTier = subscription.getTier();
        MembershipTier newTier = tierRepository.findById(request.getTargetTierId())
                .orElseThrow(() -> new InvalidOperationException("Target tier not found"));

        if (newTier.getPriority() >= currentTier.getPriority()) {
            throw new InvalidOperationException("Target tier must be lower for downgrade");
        }

        TierPricing newPricing = pricingRepository.findByTierTierIdAndDurationDurationId(
                newTier.getTierId(), subscription.getPricing().getDuration().getDurationId())
                .orElseThrow(() -> new InvalidOperationException("Pricing not found"));

        BigDecimal creditAmount = prorataCalculator.calculateProratedAmount(
                subscription.getPricing().getPrice(), newPricing.getPrice(),
                LocalDate.now(), subscription.getExpiryDate(),
                subscription.getPricing().getDuration().getDurationDays()).abs();

        Long previousTierId = currentTier.getTierId();
        subscription.setTier(newTier);
        subscription = subscriptionRepository.save(subscription);

        createAuditLog(subscription, SubscriptionAction.TIER_DOWNGRADED, previousTierId, newTier.getTierId(),
                ActionSource.USER_INITIATED, creditAmount, "CREDIT", request.getIdempotencyKey());

        return mapToResponse(subscription);
    }

    private SubscriptionResponse handleCancellation(UserSubscription subscription, ModifySubscriptionRequest request) {
        BigDecimal refundAmount = prorataCalculator.calculateRefundAmount(
                subscription.getPricing().getPrice(), LocalDate.now(),
                subscription.getStartDate(), subscription.getExpiryDate());

        subscription.setStatus(SubscriptionStatus.CANCELLED);
        subscription.setCancelledAt(LocalDateTime.now());
        subscription.setCancellationReason(request.getCancellationReason());
        subscription = subscriptionRepository.save(subscription);

        createAuditLog(subscription, SubscriptionAction.CANCELLED, subscription.getTier().getTierId(), null,
                ActionSource.USER_INITIATED, refundAmount, "CREDIT", request.getIdempotencyKey());

        return mapToResponse(subscription);
    }

    @Transactional(readOnly = true)
    public SubscriptionResponse getSubscription(Long userId) {
        UserSubscription subscription = subscriptionRepository.findByUserUserIdAndStatus(userId, SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> new SubscriptionNotFoundException("No active subscription found"));
        if (subscription.isExpired()) throw new SubscriptionNotFoundException("Subscription has expired");
        return mapToResponse(subscription);
    }

    private void createAuditLog(UserSubscription subscription, SubscriptionAction action, Long fromTierId, Long toTierId,
            ActionSource actionSource, BigDecimal proratedAmount, String prorationType, String idempotencyKey) {
        SubscriptionAuditLog auditLog = SubscriptionAuditLog.builder()
                .subscription(subscription).userId(subscription.getUser().getUserId()).action(action)
                .fromTierId(fromTierId).toTierId(toTierId).actionSource(actionSource)
                .proratedAmount(proratedAmount).prorationType(prorationType)
                .idempotencyKey(idempotencyKey).performedBy(subscription.getUser().getUserId().toString()).build();
        auditLogRepository.save(auditLog);
    }

    private SubscriptionResponse mapToResponse(UserSubscription subscription) {
        long daysRemaining = ChronoUnit.DAYS.between(LocalDate.now(), subscription.getExpiryDate());
        return SubscriptionResponse.builder()
                .subscriptionId(subscription.getSubscriptionId()).userId(subscription.getUser().getUserId())
                .tier(SubscriptionResponse.TierInfo.builder()
                        .tierId(subscription.getTier().getTierId()).name(subscription.getTier().getName())
                        .displayName(subscription.getTier().getDisplayName()).build())
                .pricing(SubscriptionResponse.PricingInfo.builder()
                        .pricingId(subscription.getPricing().getPricingId())
                        .durationName(subscription.getPricing().getDuration().getDisplayName())
                        .durationDays(subscription.getPricing().getDuration().getDurationDays())
                        .price(subscription.getPricing().getPrice()).currency(subscription.getPricing().getCurrency()).build())
                .status(subscription.getStatus()).startDate(subscription.getStartDate()).expiryDate(subscription.getExpiryDate())
                .daysRemaining((int) Math.max(0, daysRemaining)).autoRenew(subscription.getAutoRenew())
                .upgradeSource(subscription.getUpgradeSource()).build();
    }
}
