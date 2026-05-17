package com.firstclub.membership.controller;

import com.firstclub.membership.dto.response.BenefitsResponse;
import com.firstclub.membership.service.BenefitService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users/{userId}/benefits")
@RequiredArgsConstructor
public class BenefitController {

    private final BenefitService benefitService;

    @GetMapping
    public ResponseEntity<BenefitsResponse> getUserBenefits(@PathVariable Long userId) {
        return ResponseEntity.ok(benefitService.getUserBenefits(userId));
    }
}
