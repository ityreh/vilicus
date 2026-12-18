package de.ityreh.vilicus.finance.internal.web.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DebtRequest(
        @NotBlank @Size(max = 120) String name,
        @NotNull @DecimalMin(value = "0.01") BigDecimal principal,
        @NotNull @DecimalMin(value = "0") @DecimalMax("100") BigDecimal annualInterestRate,
        @NotNull @DecimalMin(value = "0.01") BigDecimal monthlyPayment,
        @NotNull LocalDate startedOn) {
}
