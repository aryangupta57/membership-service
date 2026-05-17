package com.firstclub.membership.strategy;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.firstclub.membership.entity.AppUser;
import com.firstclub.membership.entity.TierQualificationRule;
import com.firstclub.membership.entity.UserOrderStats;
import com.firstclub.membership.repository.UserOrderStatsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderValueStrategy implements QualificationStrategy {

    private final UserOrderStatsRepository orderStatsRepository;
    private final ObjectMapper objectMapper;

    @Override
    public boolean evaluate(AppUser user, TierQualificationRule rule) {
        int periodDays = extractPeriodDays(rule);
        LocalDate periodStart = LocalDate.now().minusDays(periodDays);

        Optional<UserOrderStats> statsOpt = orderStatsRepository
                .findByUserUserIdAndPeriodStartGreaterThanEqual(user.getUserId(), periodStart);

        if (statsOpt.isEmpty()) return false;

        BigDecimal orderValue = statsOpt.get().getTotalOrderValue();
        BigDecimal requiredValue = new BigDecimal(rule.getValue());

        int comparison = orderValue.compareTo(requiredValue);
        return switch (rule.getOperator()) {
            case GTE -> comparison >= 0;
            case GT -> comparison > 0;
            case LTE -> comparison <= 0;
            case LT -> comparison < 0;
            case EQ -> comparison == 0;
            default -> false;
        };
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

    @Override
    public String getRuleTypeCode() {
        return "ORDER_VALUE";
    }
}
