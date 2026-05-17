package com.firstclub.membership.repository;

import com.firstclub.membership.entity.MembershipTier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MembershipTierRepository extends JpaRepository<MembershipTier, Long> {
    List<MembershipTier> findByIsActiveTrueOrderByPriorityAsc();
    List<MembershipTier> findByPriorityGreaterThanAndIsActiveTrueOrderByPriorityAsc(Integer priority);
}
