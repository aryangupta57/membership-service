package com.firstclub.membership.entity;

import com.firstclub.membership.enums.EligibilitySource;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tier_eligibility")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TierEligibility {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "eligibility_id")
    private Long eligibilityId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tier_id", nullable = false)
    private MembershipTier tier;

    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false)
    private EligibilitySource source;

    @Column(name = "qualification_data")
    private String qualificationData;

    @Column(name = "earned_at")
    private LocalDateTime earnedAt;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "is_activated")
    @Builder.Default
    private Boolean isActivated = false;

    @Column(name = "activated_at")
    private LocalDateTime activatedAt;
}
