package de.ityreh.vilicus.finance.internal.web.dto;

import java.math.BigDecimal;
import java.util.List;

public record OverviewDto(
        String month,
        BigDecimal limitTotal,
        BigDecimal spentTotal,
        BigDecimal remainingTotal,
        List<BudgetStatusDto> budgets,
        List<BillDto> upcomingBills,
        long overdueBills) {
}
