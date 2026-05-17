package com.firstclub.membership.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class PlanResponse {
    private List<TierDetail> tiers;
    private List<DurationDetail> durations;

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class TierDetail {
        private Long tierId;
        private String name;
        private String displayName;
        private String description;
        private Integer priority;
        private List<PricingOption> pricingOptions;
        private List<BenefitDetail> benefits;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class DurationDetail {
        private Long durationId;
        private String name;
        private String displayName;
        private Integer durationDays;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PricingOption {
        private Long pricingId;
        private Long durationId;
        private String durationName;
        private Integer durationDays;
        private BigDecimal price;
        private String currency;
        private String discountText;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class BenefitDetail {
        private String code;
        private String displayName;
        private String value;
        private String config;
    }
}
