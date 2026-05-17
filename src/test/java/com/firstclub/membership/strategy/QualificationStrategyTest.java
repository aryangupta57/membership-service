package com.firstclub.membership.strategy;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.firstclub.membership.entity.AppUser;
import com.firstclub.membership.entity.TierQualificationRule;
import com.firstclub.membership.entity.UserOrderStats;
import com.firstclub.membership.enums.RuleOperator;
import com.firstclub.membership.repository.UserOrderStatsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QualificationStrategyTest {

    @Mock
    private UserOrderStatsRepository orderStatsRepository;

    private OrderCountStrategy orderCountStrategy;
    private CohortStrategy cohortStrategy;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        orderCountStrategy = new OrderCountStrategy(orderStatsRepository, objectMapper);
        cohortStrategy = new CohortStrategy(objectMapper);
    }

    @Test
    @DisplayName("OrderCountStrategy should return true when order count meets criteria")
    void orderCountStrategyShouldReturnTrueWhenCriteriaMet() {
        AppUser user = AppUser.builder().userId(1L).build();
        TierQualificationRule rule = TierQualificationRule.builder()
                .operator(RuleOperator.GTE).value("10").config("{\"period_days\": 30}").build();
        
        UserOrderStats stats = UserOrderStats.builder().orderCount(15).build();
        when(orderStatsRepository.findByUserUserIdAndPeriodStartGreaterThanEqual(eq(1L), any(LocalDate.class)))
                .thenReturn(Optional.of(stats));

        assertThat(orderCountStrategy.evaluate(user, rule)).isTrue();
    }

    @Test
    @DisplayName("OrderCountStrategy should return false when order count below criteria")
    void orderCountStrategyShouldReturnFalseWhenCriteriaNotMet() {
        AppUser user = AppUser.builder().userId(1L).build();
        TierQualificationRule rule = TierQualificationRule.builder()
                .operator(RuleOperator.GTE).value("10").config("{\"period_days\": 30}").build();
        
        UserOrderStats stats = UserOrderStats.builder().orderCount(5).build();
        when(orderStatsRepository.findByUserUserIdAndPeriodStartGreaterThanEqual(eq(1L), any(LocalDate.class)))
                .thenReturn(Optional.of(stats));

        assertThat(orderCountStrategy.evaluate(user, rule)).isFalse();
    }

    @Test
    @DisplayName("CohortStrategy should return true when user in valid cohort")
    void cohortStrategyShouldReturnTrueWhenUserInCohort() {
        AppUser user = AppUser.builder().userId(1L).cohort("VIP").build();
        TierQualificationRule rule = TierQualificationRule.builder()
                .operator(RuleOperator.IN).config("{\"cohorts\": [\"VIP\", \"PREMIUM\"]}").build();

        assertThat(cohortStrategy.evaluate(user, rule)).isTrue();
    }

    @Test
    @DisplayName("CohortStrategy should return false when user not in valid cohort")
    void cohortStrategyShouldReturnFalseWhenUserNotInCohort() {
        AppUser user = AppUser.builder().userId(1L).cohort("REGULAR").build();
        TierQualificationRule rule = TierQualificationRule.builder()
                .operator(RuleOperator.IN).config("{\"cohorts\": [\"VIP\", \"PREMIUM\"]}").build();

        assertThat(cohortStrategy.evaluate(user, rule)).isFalse();
    }
}
