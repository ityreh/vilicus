package de.ityreh.vilicus.finance.internal.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DebtCalculatorTest {

    private final LocalDate today = LocalDate.of(2026, 12, 18);

    @Test
    void zeroInterestPaysDownLinearly() {
        // 1000 at 0%, 100/month, started 5 months ago -> 500 left, 5 months to go
        DebtCalculator.Schedule schedule = DebtCalculator.schedule(
                new BigDecimal("1000"), BigDecimal.ZERO, new BigDecimal("100"),
                today.minusMonths(5), today);

        assertEquals(0, schedule.remaining().compareTo(new BigDecimal("500")));
        assertEquals(5, schedule.monthsLeft());
        assertEquals(today.plusMonths(4), schedule.payoffDate());
    }

    @Test
    void interestSlowsThePayoff() {
        // 1200 at 12% (1%/month), 100/month: interest makes it longer than 12 months
        DebtCalculator.Schedule schedule = DebtCalculator.schedule(
                new BigDecimal("1200"), new BigDecimal("12"), new BigDecimal("100"),
                today, today);

        assertEquals(0, schedule.remaining().compareTo(new BigDecimal("1200")));
        assertEquals(13, schedule.monthsLeft());
    }

    @Test
    void overpaymentClampsToZero() {
        DebtCalculator.Schedule schedule = DebtCalculator.schedule(
                new BigDecimal("100"), BigDecimal.ZERO, new BigDecimal("5000"),
                today.minusMonths(2), today);

        assertEquals(0, schedule.remaining().signum());
        assertEquals(0, schedule.monthsLeft());
        assertEquals(today.minusMonths(2), schedule.payoffDate());
    }

    @Test
    void paymentBelowInterestNeverFinishes() {
        // 24% = 2%/month -> 20 interest on 1000, a 10 payment never reduces it
        DebtCalculator.Schedule schedule = DebtCalculator.schedule(
                new BigDecimal("1000"), new BigDecimal("24"), new BigDecimal("10"),
                today, today);

        assertEquals(-1, schedule.monthsLeft());
        assertNull(schedule.payoffDate());
    }

    @Test
    void paidOffDebtHasZeroRemaining() {
        DebtCalculator.Schedule schedule = DebtCalculator.schedule(
                new BigDecimal("100"), BigDecimal.ZERO, new BigDecimal("100"),
                today.minusMonths(3), today);

        assertEquals(0, schedule.remaining().signum());
        assertEquals(0, schedule.monthsLeft());
        assertEquals(today.minusMonths(3), schedule.payoffDate());
    }
}
