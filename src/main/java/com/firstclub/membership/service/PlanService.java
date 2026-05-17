package com.firstclub.membership.service;

import com.firstclub.membership.dto.response.PlanResponse;
import com.firstclub.membership.entity.MembershipDuration;
import com.firstclub.membership.entity.MembershipTier;
import com.firstclub.membership.entity.TierBenefit;
import com.firstclub.membership.entity.TierPricing;
import com.firstclub.membership.repository.MembershipDurationRepository;
import com.firstclub.membership.repository.MembershipTierRepository;
import com.firstclub.membership.repository.TierBenefitRepository;
import com.firstclub.membership.repository.TierPricingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PlanService {

    private final MembershipTierRepository tierRepository;
    private final MembershipDurationRepository durationRepository;
    private final TierPricingRepository pricingRepository;
    private final TierBenefitRepository benefitRepository;

    @Transactional(readOnly = true)
    public PlanResponse getAllPlans() {
        List<MembershipTier> tiers = tierRepository.findByIsActiveTrueOrderByPriorityAsc();
        List<MembershipDuration> durations = durationRepository.findByIsActiveTrueOrderByDurationDaysAsc();

        return PlanResponse.builder()
                .tiers(tiers.stream().map(this::mapTier).collect(Collectors.toList()))
                .durations(durations.stream().map(d -> PlanResponse.DurationDetail.builder()
                        .durationId(d.getDurationId()).name(d.getName())
                        .displayName(d.getDisplayName()).durationDays(d.getDurationDays()).build())
                        .collect(Collectors.toList()))
                .build();
    }

    private PlanResponse.TierDetail mapTier(MembershipTier tier) {
        List<TierPricing> pricings = pricingRepository.findByTierTierIdAndIsActiveTrue(tier.getTierId());
        List<TierBenefit> benefits = benefitRepository.findByTierTierIdAndIsActiveTrue(tier.getTierId());

        return PlanResponse.TierDetail.builder()
                .tierId(tier.getTierId()).name(tier.getName()).displayName(tier.getDisplayName())
                .description(tier.getDescription()).priority(tier.getPriority())
                .pricingOptions(pricings.stream().map(p -> PlanResponse.PricingOption.builder()
                        .pricingId(p.getPricingId()).durationId(p.getDuration().getDurationId())
                        .durationName(p.getDuration().getDisplayName()).durationDays(p.getDuration().getDurationDays())
                        .price(p.getPrice()).currency(p.getCurrency()).discountText(p.getDiscountText()).build())
                        .collect(Collectors.toList()))
                .benefits(benefits.stream().map(b -> PlanResponse.BenefitDetail.builder()
                        .code(b.getBenefitType().getCode()).displayName(b.getBenefitType().getDisplayName())
                        .value(b.getBenefitValue()).config(b.getConfig()).build())
                        .collect(Collectors.toList()))
                .build();
    }
}
