package de.ityreh.vilicus.finance.internal.web.dto;

import de.ityreh.vilicus.finance.internal.domain.Cadence;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateBillRequest(
        @NotBlank @Size(max = 120) String name,
        @NotNull @DecimalMin(value = "0.01") BigDecimal amount,
        @NotNull Cadence cadence,
        @NotNull LocalDate nextDueDate,
        Long accountId,
        Long categoryId) {
}
