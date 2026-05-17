package com.firstclub.membership.dto.request;

import com.firstclub.membership.enums.SubscriptionAction;
import com.firstclub.membership.enums.UpgradeSource;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ModifySubscriptionRequest {
    @NotNull(message = "Action is required")
    private SubscriptionAction action;
    private Long targetTierId;
    private UpgradeSource upgradeSource;
    private String cancellationReason;
    private String idempotencyKey;
}
