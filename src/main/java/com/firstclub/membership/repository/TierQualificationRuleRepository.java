package com.firstclub.membership.repository;

import com.firstclub.membership.entity.TierQualificationRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TierQualificationRuleRepository extends JpaRepository<TierQualificationRule, Long> {
    List<TierQualificationRule> findByTierTierIdAndIsActiveTrue(Long tierId);
}
