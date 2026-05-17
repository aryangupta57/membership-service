package com.firstclub.membership.service;

import com.firstclub.membership.entity.SubscriptionAuditLog;
import com.firstclub.membership.repository.SubscriptionAuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final SubscriptionAuditLogRepository auditLogRepository;

    @Transactional(readOnly = true)
    public List<SubscriptionAuditLog> getHistory(Long userId) {
        return auditLogRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
}
