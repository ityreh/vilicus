package de.ityreh.vilicus.finance.internal.web.dto;

import java.math.BigDecimal;

public record BudgetStatusDto(
        Long categoryId,
        String categoryName,
        BigDecimal limitAmount,
        BigDecimal spent,
        BigDecimal remaining) {
}
