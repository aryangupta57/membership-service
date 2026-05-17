package com.firstclub.membership.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tier_qualification_config")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TierQualificationConfig {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "config_id")
    private Long configId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tier_id", nullable = false, unique = true)
    private MembershipTier tier;

    @Column(name = "rule_combination")
    @Builder.Default
    private String ruleCombination = "OR";

    @Column(name = "can_be_purchased")
    @Builder.Default
    private Boolean canBePurchased = true;

    @Column(name = "evaluation_period")
    @Builder.Default
    private Integer evaluationPeriod = 30;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
