package com.firstclub.membership.repository;

import com.firstclub.membership.entity.MembershipDuration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MembershipDurationRepository extends JpaRepository<MembershipDuration, Long> {
    List<MembershipDuration> findByIsActiveTrueOrderByDurationDaysAsc();
}
