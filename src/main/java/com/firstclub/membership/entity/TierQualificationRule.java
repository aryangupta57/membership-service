package com.firstclub.membership.entity;

import com.firstclub.membership.enums.RuleOperator;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tier_qualification_rule")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TierQualificationRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rule_id")
    private Long ruleId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tier_id", nullable = false)
    private MembershipTier tier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rule_type_id", nullable = false)
    private QualificationRuleType ruleType;

    @Enumerated(EnumType.STRING)
    @Column(name = "rule_operator", nullable = false)
    private RuleOperator operator;

    @Column(name = "rule_value", nullable = false)
    private String value;

    @Column(name = "config")
    private String config;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}