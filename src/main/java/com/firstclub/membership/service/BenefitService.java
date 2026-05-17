package com.firstclub.membership.service;

import com.firstclub.membership.dto.response.BenefitsResponse;
import com.firstclub.membership.entity.TierBenefit;
import com.firstclub.membership.entity.UserSubscription;
import com.firstclub.membership.enums.SubscriptionStatus;
import com.firstclub.membership.repository.TierBenefitRepository;
import com.firstclub.membership.repository.UserSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BenefitService {

    private final UserSubscriptionRepository subscriptionRepository;
    private final TierBenefitRepository tierBenefitRepository;

    @Transactional(readOnly = true)
    public BenefitsResponse getUserBenefits(Long userId) {
        Optional<UserSubscription> subscriptionOpt = subscriptionRepository.findByUserUserIdAndStatus(userId, SubscriptionStatus.ACTIVE);

        if (subscriptionOpt.isEmpty() || subscriptionOpt.get().isExpired()) {
            return BenefitsResponse.builder().userId(userId).hasActiveSubscription(false)
                    .tierName(null).benefits(Collections.emptyList()).build();
        }

        UserSubscription subscription = subscriptionOpt.get();
        List<TierBenefit> tierBenefits = tierBenefitRepository.findByTierTierIdAndIsActiveTrue(subscription.getTier().getTierId());

        return BenefitsResponse.builder()
                .userId(userId).hasActiveSubscription(true).tierName(subscription.getTier().getDisplayName())
                .benefits(tierBenefits.stream().map(b -> BenefitsResponse.ApplicableBenefit.builder()
                        .code(b.getBenefitType().getCode()).displayName(b.getBenefitType().getDisplayName())
                        .valueType(b.getBenefitType().getValueType().name()).value(b.getBenefitValue())
                        .config(b.getConfig()).build()).collect(Collectors.toList()))
                .build();
    }
}
