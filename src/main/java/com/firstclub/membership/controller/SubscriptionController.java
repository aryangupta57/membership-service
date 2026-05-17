package com.firstclub.membership.controller;

import com.firstclub.membership.dto.request.ModifySubscriptionRequest;
import com.firstclub.membership.dto.request.SubscribeRequest;
import com.firstclub.membership.dto.response.EligibilityResponse;
import com.firstclub.membership.dto.response.SubscriptionResponse;
import com.firstclub.membership.entity.SubscriptionAuditLog;
import com.firstclub.membership.service.AuditService;
import com.firstclub.membership.service.SubscriptionService;
import com.firstclub.membership.service.TierEvaluationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;
    private final TierEvaluationService tierEvaluationService;
    private final AuditService auditService;

    @PostMapping("/subscriptions")
    public ResponseEntity<SubscriptionResponse> subscribe(@Valid @RequestBody SubscribeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(subscriptionService.subscribe(request));
    }

    @GetMapping("/users/{userId}/subscription")
    public ResponseEntity<SubscriptionResponse> getSubscription(@PathVariable Long userId) {
        return ResponseEntity.ok(subscriptionService.getSubscription(userId));
    }

    @PatchMapping("/users/{userId}/subscription")
    public ResponseEntity<SubscriptionResponse> modifySubscription(@PathVariable Long userId, @Valid @RequestBody ModifySubscriptionRequest request) {
        return ResponseEntity.ok(subscriptionService.modifySubscription(userId, request));
    }

    @GetMapping("/users/{userId}/eligibility")
    public ResponseEntity<EligibilityResponse> getEligibility(@PathVariable Long userId) {
        return ResponseEntity.ok(tierEvaluationService.getEligibility(userId));
    }

    @GetMapping("/users/{userId}/subscription/history")
    public ResponseEntity<List<SubscriptionAuditLog>> getHistory(@PathVariable Long userId) {
        return ResponseEntity.ok(auditService.getHistory(userId));
    }
}
