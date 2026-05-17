package com.firstclub.membership.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tier_benefit")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TierBenefit {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tier_benefit_id")
    private Long tierBenefitId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tier_id", nullable = false)
    private MembershipTier tier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "benefit_type_id", nullable = false)
    private BenefitType benefitType;

    @Column(name = "benefit_value", nullable = false)
    private String benefitValue;

    @Column(name = "config")
    private String config;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
