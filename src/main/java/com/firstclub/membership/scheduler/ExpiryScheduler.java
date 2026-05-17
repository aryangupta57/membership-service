package com.firstclub.membership.scheduler;

import com.firstclub.membership.service.SubscriptionExpiryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ExpiryScheduler {

    private final SubscriptionExpiryService expiryService;

    @Scheduled(cron = "0 1 0 * * *")
    public void processExpiredSubscriptions() {
        log.info("Starting daily expiry job");
        expiryService.processExpiredSubscriptions();
    }

    @Scheduled(cron = "0 0 * * * *")
    public void sendExpiryReminders() {
        log.info("Starting reminder job");
        expiryService.sendExpiryReminders();
    }

    @Scheduled(cron = "0 30 0 * * *")
    public void expireUnusedEligibilities() {
        log.info("Starting eligibility expiry job");
        expiryService.expireUnusedEligibilities();
    }
}
