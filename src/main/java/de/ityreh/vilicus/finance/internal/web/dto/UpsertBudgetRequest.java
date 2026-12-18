package de.ityreh.vilicus.finance.internal.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record UpsertBudgetRequest(
        @NotNull @DecimalMin(value = "0.01") BigDecimal limitAmount) {
}
