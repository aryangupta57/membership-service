package com.firstclub.membership.repository;

import com.firstclub.membership.entity.UserSubscription;
import com.firstclub.membership.enums.SubscriptionStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserSubscriptionRepository extends JpaRepository<UserSubscription, Long> {
    Optional<UserSubscription> findByUserUserIdAndStatus(Long userId, SubscriptionStatus status);

    @Query("SELECT s FROM UserSubscription s WHERE s.expiryDate < :today AND s.status = :status ORDER BY s.expiryDate ASC")
    Slice<UserSubscription> findExpiredActiveSubscriptions(@Param("today") LocalDate today, @Param("status") SubscriptionStatus status, Pageable pageable);

    List<UserSubscription> findByExpiryDateAndStatus(LocalDate expiryDate, SubscriptionStatus status);
}
