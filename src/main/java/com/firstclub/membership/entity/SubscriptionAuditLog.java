package com.firstclub.membership.entity;

import com.firstclub.membership.enums.ActionSource;
import com.firstclub.membership.enums.SubscriptionAction;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "subscription_audit_log")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SubscriptionAuditLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "audit_id")
    private Long auditId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subscription_id", nullable = false)
    private UserSubscription subscription;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false)
    private SubscriptionAction action;

    @Column(name = "from_tier_id")
    private Long fromTierId;

    @Column(name = "to_tier_id")
    private Long toTierId;

    @Column(name = "from_pricing_id")
    private Long fromPricingId;

    @Column(name = "to_pricing_id")
    private Long toPricingId;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_source")
    private ActionSource actionSource;

    @Column(name = "prorated_amount")
    private BigDecimal proratedAmount;

    @Column(name = "proration_type")
    private String prorationType;

    @Column(name = "metadata")
    private String metadata;

    @Column(name = "idempotency_key", unique = true)
    private String idempotencyKey;

    @Column(name = "performed_by")
    private String performedBy;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
