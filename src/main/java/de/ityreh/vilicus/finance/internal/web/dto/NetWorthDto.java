package de.ityreh.vilicus.finance.internal.web.dto;

import java.math.BigDecimal;

public record NetWorthDto(BigDecimal assets, BigDecimal liabilities, BigDecimal netWorth) {
}
