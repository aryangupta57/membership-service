package com.firstclub.membership.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "membership_tier")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MembershipTier {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tier_id")
    private Long tierId;

    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Column(name = "display_name", nullable = false)
    private String displayName;

    @Column(name = "description")
    private String description;

    @Column(name = "priority", nullable = false)
    private Integer priority;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "tier", fetch = FetchType.LAZY)
    @Builder.Default
    private List<TierPricing> pricings = new ArrayList<>();

    @OneToMany(mappedBy = "tier", fetch = FetchType.LAZY)
    @Builder.Default
    private List<TierBenefit> benefits = new ArrayList<>();
}
