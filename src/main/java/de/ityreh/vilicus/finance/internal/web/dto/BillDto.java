package de.ityreh.vilicus.finance.internal.web.dto;

import de.ityreh.vilicus.finance.internal.domain.Cadence;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A tracked bill. {@code nextDueDate} is derived: it advances while matching
 * transactions exist, and {@code state} is overdue when the date passed
 * without one.
 */
public record BillDto(
        Long id,
        String name,
        BigDecimal amount,
        Cadence cadence,
        LocalDate nextDueDate,
        BillState state,
        boolean paid,
        Long accountId,
        Long categoryId) {
}
