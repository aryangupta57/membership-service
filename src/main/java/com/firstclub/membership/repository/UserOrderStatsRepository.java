package com.firstclub.membership.repository;

import com.firstclub.membership.entity.UserOrderStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface UserOrderStatsRepository extends JpaRepository<UserOrderStats, Long> {
    Optional<UserOrderStats> findByUserUserIdAndPeriodStart(Long userId, LocalDate periodStart);
    Optional<UserOrderStats> findByUserUserIdAndPeriodStartGreaterThanEqual(Long userId, LocalDate periodStart);
}
