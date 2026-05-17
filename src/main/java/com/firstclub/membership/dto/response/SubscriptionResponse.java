package com.firstclub.membership.dto.response;

import com.firstclub.membership.enums.SubscriptionStatus;
import com.firstclub.membership.enums.UpgradeSource;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class SubscriptionResponse {
    private Long subscriptionId;
    private Long userId;
    private TierInfo tier;
    private PricingInfo pricing;
    private SubscriptionStatus status;
    private LocalDate startDate;
    private LocalDate expiryDate;
    private Integer daysRemaining;
    private Boolean autoRenew;
    private UpgradeSource upgradeSource;

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class TierInfo {
        private Long tierId;
        private String name;
        private String displayName;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PricingInfo {
        private Long pricingId;
        private String durationName;
        private Integer durationDays;
        private BigDecimal price;
        private String currency;
    }
}
