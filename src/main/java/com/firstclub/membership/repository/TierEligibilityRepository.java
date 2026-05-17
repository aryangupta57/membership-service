package com.firstclub.membership.repository;

import com.firstclub.membership.entity.TierEligibility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TierEligibilityRepository extends JpaRepository<TierEligibility, Long> {
    Optional<TierEligibility> findByUserUserIdAndTierTierIdAndIsActivatedFalse(Long userId, Long tierId);
    List<TierEligibility> findByUserUserIdAndIsActivatedFalse(Long userId);

    @Modifying
    @Query("UPDATE TierEligibility e SET e.isActivated = true WHERE e.isActivated = false AND e.expiresAt < :now")
    int markExpiredEligibilities(@Param("now") LocalDateTime now);
}
