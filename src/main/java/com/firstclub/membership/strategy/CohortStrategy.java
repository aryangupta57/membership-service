package com.firstclub.membership.strategy;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.firstclub.membership.entity.AppUser;
import com.firstclub.membership.entity.TierQualificationRule;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class CohortStrategy implements QualificationStrategy {

    private final ObjectMapper objectMapper;

    @Override
    public boolean evaluate(AppUser user, TierQualificationRule rule) {
        if (user.getCohort() == null || user.getCohort().isEmpty()) return false;

        List<String> validCohorts = extractCohorts(rule);
        if (validCohorts.isEmpty()) return false;

        boolean isInList = validCohorts.contains(user.getCohort());

        return switch (rule.getOperator()) {
            case IN -> isInList;
            case NOT_IN -> !isInList;
            default -> false;
        };
    }

    @SuppressWarnings("unchecked")
    private List<String> extractCohorts(TierQualificationRule rule) {
        try {
            if (rule.getConfig() != null && !rule.getConfig().isEmpty()) {
                Map<String, Object> config = objectMapper.readValue(rule.getConfig(), new TypeReference<>() {});
                if (config.containsKey("cohorts")) {
                    return (List<String>) config.get("cohorts");
                }
            }
        } catch (Exception e) {
            log.warn("Failed to parse config: {}", e.getMessage());
        }
        return Collections.emptyList();
    }

    @Override
    public String getRuleTypeCode() {
        return "USER_COHORT";
    }
}
