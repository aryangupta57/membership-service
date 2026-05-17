package com.firstclub.membership.repository;

import com.firstclub.membership.entity.SubscriptionAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionAuditLogRepository extends JpaRepository<SubscriptionAuditLog, Long> {
    Optional<SubscriptionAuditLog> findByIdempotencyKey(String idempotencyKey);
    List<SubscriptionAuditLog> findByUserIdOrderByCreatedAtDesc(Long userId);
}
