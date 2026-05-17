package com.firstclub.membership.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class SubscribeRequest {
    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Tier ID is required")
    private Long tierId;

    @NotNull(message = "Duration ID is required")
    private Long durationId;

    private Boolean autoRenew = true;
    private String idempotencyKey;
}
