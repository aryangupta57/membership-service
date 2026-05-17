package com.firstclub.membership.service;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
public class ProrataCalculator {

    public BigDecimal calculateProratedAmount(BigDecimal currentPrice, BigDecimal newPrice, 
            LocalDate switchDate, LocalDate cycleEndDate, int cycleTotalDays) {
        if (currentPrice == null || newPrice == null) return BigDecimal.ZERO;
        long daysRemaining = ChronoUnit.DAYS.between(switchDate, cycleEndDate);
        if (daysRemaining <= 0) return BigDecimal.ZERO;
        BigDecimal priceDifference = newPrice.subtract(currentPrice);
        BigDecimal dailyRate = priceDifference.divide(BigDecimal.valueOf(cycleTotalDays), 4, RoundingMode.HALF_UP);
        return dailyRate.multiply(BigDecimal.valueOf(daysRemaining)).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateRefundAmount(BigDecimal paidPrice, LocalDate cancellationDate, 
            LocalDate startDate, LocalDate expiryDate) {
        if (paidPrice == null) return BigDecimal.ZERO;
        long totalDays = ChronoUnit.DAYS.between(startDate, expiryDate);
        long usedDays = ChronoUnit.DAYS.between(startDate, cancellationDate);
        long remainingDays = totalDays - usedDays;
        if (remainingDays <= 0 || totalDays <= 0) return BigDecimal.ZERO;
        BigDecimal dailyRate = paidPrice.divide(BigDecimal.valueOf(totalDays), 4, RoundingMode.HALF_UP);
        return dailyRate.multiply(BigDecimal.valueOf(remainingDays)).setScale(2, RoundingMode.HALF_UP);
    }
}
