package com.firstclub.membership.entity;

import com.firstclub.membership.enums.ValueType;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "qualification_rule_type")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class QualificationRuleType {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rule_type_id")
    private Long ruleTypeId;

    @Column(name = "code", nullable = false, unique = true)
    private String code;

    @Column(name = "display_name", nullable = false)
    private String displayName;

    @Column(name = "description")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "value_type", nullable = false)
    private ValueType valueType;

    @Column(name = "supported_operators")
    private String supportedOperators;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
