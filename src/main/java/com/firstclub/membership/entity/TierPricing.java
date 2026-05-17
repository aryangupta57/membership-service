package com.firstclub.membership.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tier_pricing")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TierPricing {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pricing_id")
    private Long pricingId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tier_id", nullable = false)
    private MembershipTier tier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "duration_id", nullable = false)
    private MembershipDuration duration;

    @Column(name = "price", nullable = false)
    private BigDecimal price;

    @Column(name = "currency")
    @Builder.Default
    private String currency = "INR";

    @Column(name = "discount_text")
    private String discountText;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
