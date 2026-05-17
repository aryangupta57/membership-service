package com.firstclub.membership.dto.response;

import com.firstclub.membership.enums.EligibilitySource;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class EligibilityResponse {
    private Long userId;
    private List<EligibleTier> eligibleTiers;

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class EligibleTier {
        private Long tierId;
        private String tierName;
        private String displayName;
        private EligibilitySource source;
        private LocalDateTime earnedAt;
        private LocalDateTime expiresAt;
        private Boolean isActivated;
    }
}
