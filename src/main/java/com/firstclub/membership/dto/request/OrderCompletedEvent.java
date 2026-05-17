package com.firstclub.membership.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderCompletedEvent {
    @NotNull(message = "User ID is required")
    private Long userId;
    
    @NotNull(message = "Order ID is required")
    private Long orderId;
    
    @NotNull(message = "Order value is required")
    private BigDecimal orderValue;
    
    private LocalDateTime orderDate;
}
