package com.firstclub.membership.service;

import com.firstclub.membership.entity.SubscriptionAuditLog;
import com.firstclub.membership.entity.UserSubscription;
import com.firstclub.membership.enums.ActionSource;
import com.firstclub.membership.enums.SubscriptionAction;
import com.firstclub.membership.enums.SubscriptionStatus;
import com.firstclub.membership.repository.SubscriptionAuditLogRepository;
import com.firstclub.membership.repository.TierEligibilityRepository;
import com.firstclub.membership.repository.UserSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionExpiryService {

    private static final int BATCH_SIZE = 100;
    private final UserSubscriptionRepository subscriptionRepository;
    private final SubscriptionAuditLogRepository auditLogRepository;
    private final TierEligibilityRepository eligibilityRepository;

    public void processExpiredSubscriptions() {
        LocalDate today = LocalDate.now();
        int page = 0;
        int totalExpired = 0;
        Slice<UserSubscription> batch;

        do {
            batch = subscriptionRepository.findExpiredActiveSubscriptions(today, SubscriptionStatus.ACTIVE, PageRequest.of(page, BATCH_SIZE));
            for (UserSubscription subscription : batch.getContent()) {
                try {
                    expireSubscription(subscription);
                    totalExpired++;
                } catch (Exception e) {
                    log.error("Failed to expire subscription {}: {}", subscription.getSubscriptionId(), e.getMessage());
                }
            }
            page++;
        } while (batch.hasNext());

        log.info("Expiry job completed: expired={}", totalExpired);
    }

    @Transactional
    public void expireSubscription(UserSubscription subscription) {
        if (subscription.getStatus() != SubscriptionStatus.ACTIVE) return;

        subscription.setStatus(SubscriptionStatus.EXPIRED);
        subscriptionRepository.save(subscription);

        SubscriptionAuditLog auditLog = SubscriptionAuditLog.builder()
                .subscription(subscription).userId(subscription.getUser().getUserId())
                .action(SubscriptionAction.EXPIRED).fromTierId(subscription.getTier().getTierId())
                .actionSource(ActionSource.SYSTEM_AUTO).performedBy("SYSTEM").build();
        auditLogRepository.save(auditLog);

        log.info("Expired subscription {} for user {}", subscription.getSubscriptionId(), subscription.getUser().getUserId());
    }

    public void sendExpiryReminders() {
        LocalDate today = LocalDate.now();
        sendReminders(today.plusDays(7), "in 7 days");
        sendReminders(today.plusDays(3), "in 3 days");
        sendReminders(today.plusDays(1), "tomorrow");
    }

    private void sendReminders(LocalDate expiryDate, String timeframe) {
        List<UserSubscription> subscriptions = subscriptionRepository.findByExpiryDateAndStatus(expiryDate, SubscriptionStatus.ACTIVE);
        log.debug("Would send {} reminders for subscriptions expiring {}", subscriptions.size(), timeframe);
    }

    @Transactional
    public void expireUnusedEligibilities() {
        int count = eligibilityRepository.markExpiredEligibilities(LocalDateTime.now());
        log.info("Expired {} unused tier eligibilities", count);
    }
}
