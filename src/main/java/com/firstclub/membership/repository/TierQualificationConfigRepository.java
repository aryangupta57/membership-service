package com.firstclub.membership.repository;

import com.firstclub.membership.entity.TierQualificationConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface TierQualificationConfigRepository extends JpaRepository<TierQualificationConfig, Long> {
    Optional<TierQualificationConfig> findByTierTierId(Long tierId);
}
