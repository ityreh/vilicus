package de.ityreh.vilicus.finance.internal.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Annuity amortization for a debt: one payment per month starting on
 * {@code startedOn}, interest on the remaining balance, payment on the payment
 * date itself not counted as made yet. Pure and unit-tested.
 */
public final class DebtCalculator {

    /** monthsLeft = -1 when the payment never covers the interest. */
    public record Schedule(BigDecimal remaining, int monthsLeft, LocalDate payoffDate) {
    }

    private static final int MAX_MONTHS = 1200;

    private DebtCalculator() {
    }

    public static Schedule schedule(BigDecimal principal, BigDecimal annualInterestRate,
                                    BigDecimal monthlyPayment, LocalDate startedOn, LocalDate today) {
        BigDecimal monthlyRate = annualInterestRate
                .divide(BigDecimal.valueOf(1200), 10, RoundingMode.HALF_UP);
        BigDecimal remaining = principal;
        LocalDate cursor = startedOn;
        int guard = 0;

        // payments already made: everything strictly before today
        LocalDate lastPayment = null;
        while (remaining.signum() > 0 && cursor.isBefore(today) && guard++ < MAX_MONTHS) {
            remaining = pay(remaining, monthlyRate, monthlyPayment);
            lastPayment = cursor;
            cursor = cursor.plusMonths(1);
        }
        BigDecimal remainingToday = remaining;

        int monthsLeft = 0;
        while (remaining.signum() > 0 && guard++ < 2 * MAX_MONTHS) {
            remaining = pay(remaining, monthlyRate, monthlyPayment);
            monthsLeft++;
            lastPayment = cursor;
            cursor = cursor.plusMonths(1);
        }

        if (remaining.signum() > 0) {
            return new Schedule(remainingToday, -1, null);
        }
        return new Schedule(remainingToday, monthsLeft, lastPayment);
    }

    private static BigDecimal pay(BigDecimal remaining, BigDecimal monthlyRate, BigDecimal payment) {
        BigDecimal interest = remaining.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal next = remaining.add(interest).subtract(payment);
        return next.signum() < 0 ? BigDecimal.ZERO : next;
    }
}
