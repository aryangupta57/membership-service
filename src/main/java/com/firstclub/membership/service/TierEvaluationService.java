package com.firstclub.membership.service;

import com.firstclub.membership.dto.request.OrderCompletedEvent;
import com.firstclub.membership.dto.response.EligibilityResponse;
import com.firstclub.membership.entity.*;
import com.firstclub.membership.repository.*;
import com.firstclub.membership.enums.EligibilitySource;
import com.firstclub.membership.enums.SubscriptionStatus;
import com.firstclub.membership.strategy.QualificationStrategy;
import com.firstclub.membership.strategy.QualificationStrategyFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TierEvaluationService {

    private final UserOrderStatsRepository orderStatsRepository;
    private final MembershipTierRepository tierRepository;
    private final TierQualificationRuleRepository ruleRepository;
    private final TierQualificationConfigRepository configRepository;
    private final TierEligibilityRepository eligibilityRepository;
    private final UserSubscriptionRepository subscriptionRepository;
    private final AppUserRepository userRepository;
    private final QualificationStrategyFactory strategyFactory;

    @Async("tierEvaluationExecutor")
    @Transactional
    public void processOrderCompleted(OrderCompletedEvent event) {
        updateOrderStats(event);
        evaluateTierEligibility(event.getUserId());
    }

    private void updateOrderStats(OrderCompletedEvent event) {
        LocalDate periodStart = LocalDate.now().withDayOfMonth(1);
        LocalDate periodEnd = periodStart.plusMonths(1).minusDays(1);

        UserOrderStats stats = orderStatsRepository.findByUserUserIdAndPeriodStart(event.getUserId(), periodStart)
                .orElseGet(() -> {
                    AppUser user = userRepository.findById(event.getUserId())
                            .orElseThrow(() -> new RuntimeException("User not found"));
                    return UserOrderStats.builder().user(user).periodStart(periodStart).periodEnd(periodEnd)
                            .orderCount(0).totalOrderValue(BigDecimal.ZERO).build();
                });

        stats.setOrderCount(stats.getOrderCount() + 1);
        stats.setTotalOrderValue(stats.getTotalOrderValue().add(event.getOrderValue()));
        stats.setLastOrderDate(LocalDate.now());
        orderStatsRepository.save(stats);

        log.debug("Updated order stats for user {}: count={}, value={}", event.getUserId(), stats.getOrderCount(), stats.getTotalOrderValue());
    }

    @Transactional
    public void evaluateTierEligibility(Long userId) {
        Optional<UserSubscription> activeSubscription = subscriptionRepository.findByUserUserIdAndStatus(userId, SubscriptionStatus.ACTIVE);
        if (activeSubscription.isEmpty()) return;

        MembershipTier currentTier = activeSubscription.get().getTier();
        AppUser user = activeSubscription.get().getUser();

        List<MembershipTier> higherTiers = tierRepository.findByPriorityGreaterThanAndIsActiveTrueOrderByPriorityAsc(currentTier.getPriority());

        for (MembershipTier tier : higherTiers) {
            if (eligibilityRepository.findByUserUserIdAndTierTierIdAndIsActivatedFalse(userId, tier.getTierId()).isPresent()) continue;

            if (evaluateQualificationRules(user, tier)) {
                createEligibility(user, tier);
                log.info("User {} is now eligible for tier {}", userId, tier.getName());
            }
        }
    }

    private boolean evaluateQualificationRules(AppUser user, MembershipTier tier) {
        List<TierQualificationRule> rules = ruleRepository.findByTierTierIdAndIsActiveTrue(tier.getTierId());
        if (rules.isEmpty()) return false;

        TierQualificationConfig config = configRepository.findByTierTierId(tier.getTierId())
                .orElse(TierQualificationConfig.builder().ruleCombination("OR").build());

        boolean isAnd = "AND".equalsIgnoreCase(config.getRuleCombination());

        for (TierQualificationRule rule : rules) {
            QualificationStrategy strategy = strategyFactory.getStrategy(rule.getRuleType().getCode());
            boolean passed = strategy.evaluate(user, rule);

            if (isAnd && !passed) return false;
            if (!isAnd && passed) return true;
        }

        return isAnd;
    }

    private void createEligibility(AppUser user, MembershipTier tier) {
        TierEligibility eligibility = TierEligibility.builder()
                .user(user).tier(tier).source(EligibilitySource.EARNED)
                .qualificationData("{\"reason\": \"Qualification rules met\"}")
                .earnedAt(LocalDateTime.now()).expiresAt(LocalDateTime.now().plusDays(30)).isActivated(false).build();
        eligibilityRepository.save(eligibility);
    }

    @Transactional(readOnly = true)
    public EligibilityResponse getEligibility(Long userId) {
        List<TierEligibility> eligibilities = eligibilityRepository.findByUserUserIdAndIsActivatedFalse(userId);

        return EligibilityResponse.builder().userId(userId)
                .eligibleTiers(eligibilities.stream()
                        .filter(e -> e.getExpiresAt() == null || e.getExpiresAt().isAfter(LocalDateTime.now()))
                        .map(e -> EligibilityResponse.EligibleTier.builder()
                                .tierId(e.getTier().getTierId()).tierName(e.getTier().getName())
                                .displayName(e.getTier().getDisplayName()).source(e.getSource())
                                .earnedAt(e.getEarnedAt()).expiresAt(e.getExpiresAt()).isActivated(e.getIsActivated()).build())
                        .collect(Collectors.toList()))
                .build();
    }
}
