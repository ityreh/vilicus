package de.ityreh.vilicus.finance.internal.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DebtDto(
        Long id,
        String name,
        BigDecimal principal,
        BigDecimal annualInterestRate,
        BigDecimal monthlyPayment,
        LocalDate startedOn,
        BigDecimal remaining,
        int monthsLeft,
        LocalDate payoffDate,
        boolean paid) {
}
