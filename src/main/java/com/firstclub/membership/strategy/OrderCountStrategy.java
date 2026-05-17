package com.firstclub.membership.strategy;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.firstclub.membership.entity.AppUser;
import com.firstclub.membership.entity.TierQualificationRule;
import com.firstclub.membership.entity.UserOrderStats;
import com.firstclub.membership.enums.RuleOperator;
import com.firstclub.membership.repository.UserOrderStatsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderCountStrategy implements QualificationStrategy {

    private final UserOrderStatsRepository orderStatsRepository;
    private final ObjectMapper objectMapper;

    @Override
    public boolean evaluate(AppUser user, TierQualificationRule rule) {
        int periodDays = extractPeriodDays(rule);
        LocalDate periodStart = LocalDate.now().minusDays(periodDays);

        Optional<UserOrderStats> statsOpt = orderStatsRepository
                .findByUserUserIdAndPeriodStartGreaterThanEqual(user.getUserId(), periodStart);

        if (statsOpt.isEmpty()) return false;

        int orderCount = statsOpt.get().getOrderCount();
        int requiredCount = Integer.parseInt(rule.getValue());

        return evaluateOperator(rule.getOperator(), orderCount, requiredCount);
    }

    private int extractPeriodDays(TierQualificationRule rule) {
        try {
            if (rule.getConfig() != null && !rule.getConfig().isEmpty()) {
                Map<String, Object> config = objectMapper.readValue(rule.getConfig(), new TypeReference<>() {});
                if (config.containsKey("period_days")) {
                    return ((Number) config.get("period_days")).intValue();
                }
            }
        } catch (Exception e) {
            log.warn("Failed to parse config: {}", e.getMessage());
        }
        return 30;
    }

    private boolean evaluateOperator(RuleOperator operator, int actual, int required) {
        return switch (operator) {
            case GTE -> actual >= required;
            case GT -> actual > required;
            case LTE -> actual <= required;
            case LT -> actual < required;
            case EQ -> actual == required;
            default -> false;
        };
    }

    @Override
    public String getRuleTypeCode() {
        return "ORDER_COUNT";
    }
}
