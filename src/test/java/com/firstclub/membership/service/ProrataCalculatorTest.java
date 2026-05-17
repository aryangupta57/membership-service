package com.firstclub.membership.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.assertj.core.api.Assertions.assertThat;

class ProrataCalculatorTest {

    private ProrataCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new ProrataCalculator();
    }

    @Test
    @DisplayName("Should calculate correct prorated amount for upgrade")
    void shouldCalculateCorrectProratedAmountForUpgrade() {
        BigDecimal result = calculator.calculateProratedAmount(
                new BigDecimal("99.00"), new BigDecimal("199.00"),
                LocalDate.of(2026, 5, 16), LocalDate.of(2026, 5, 31), 30);
        assertThat(result).isEqualByComparingTo(new BigDecimal("50.00"));
    }

    @Test
    @DisplayName("Should calculate refund for mid-cycle cancellation")
    void shouldCalculateRefundForMidCycleCancellation() {
        BigDecimal result = calculator.calculateRefundAmount(
                new BigDecimal("149.00"), LocalDate.of(2026, 5, 11),
                LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 31));
        assertThat(result).isEqualByComparingTo(new BigDecimal("99.33"));
    }

    @Test
    @DisplayName("Should return zero when no days remaining")
    void shouldReturnZeroWhenNoDaysRemaining() {
        BigDecimal result = calculator.calculateProratedAmount(
                new BigDecimal("99.00"), new BigDecimal("199.00"),
                LocalDate.of(2026, 5, 31), LocalDate.of(2026, 5, 31), 30);
        assertThat(result).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Should return zero for null prices")
    void shouldReturnZeroForNullPrices() {
        BigDecimal result = calculator.calculateProratedAmount(null, null,
                LocalDate.now(), LocalDate.now().plusDays(15), 30);
        assertThat(result).isEqualByComparingTo(BigDecimal.ZERO);
    }
}
