package de.ityreh.vilicus.finance.internal.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record GoalDto(
        Long id,
        String name,
        BigDecimal targetAmount,
        LocalDate targetDate,
        Long accountId,
        LocalDate startedOn,
        BigDecimal progress,
        boolean achieved,
        String status) {
}
