package com.firstclub.membership.controller;

import com.firstclub.membership.dto.request.OrderCompletedEvent;
import com.firstclub.membership.dto.response.ApiResponse;
import com.firstclub.membership.service.TierEvaluationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller to receive order events from external services.
 * This triggers tier eligibility evaluation.
 */
@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
@Slf4j
public class OrderEventController {

    private final TierEvaluationService tierEvaluationService;

    @PostMapping("/order-completed")
    public ResponseEntity<ApiResponse<String>> handleOrderCompleted(@Valid @RequestBody OrderCompletedEvent event) {
        log.info("Received order completed event for user {}, order {}, value {}", 
                event.getUserId(), event.getOrderId(), event.getOrderValue());
        
        tierEvaluationService.processOrderCompleted(event);
        
        return ResponseEntity.ok(ApiResponse.success("Order event processed successfully", null));
    }
}
