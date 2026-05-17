package com.firstclub.membership.dto.response;

import lombok.*;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class BenefitsResponse {
    private Long userId;
    private String tierName;
    private Boolean hasActiveSubscription;
    private List<ApplicableBenefit> benefits;

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ApplicableBenefit {
        private String code;
        private String displayName;
        private String valueType;
        private String value;
        private String config;
    }
}
