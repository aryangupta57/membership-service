package com.firstclub.membership.repository;

import com.firstclub.membership.entity.TierPricing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TierPricingRepository extends JpaRepository<TierPricing, Long> {
    Optional<TierPricing> findByTierTierIdAndDurationDurationId(Long tierId, Long durationId);
    List<TierPricing> findByTierTierIdAndIsActiveTrue(Long tierId);
}
