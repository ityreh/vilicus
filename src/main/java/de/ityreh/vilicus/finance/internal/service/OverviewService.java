package de.ityreh.vilicus.finance.internal.service;

import de.ityreh.vilicus.finance.internal.web.dto.BillDto;
import de.ityreh.vilicus.finance.internal.web.dto.BillState;
import de.ityreh.vilicus.finance.internal.web.dto.BudgetStatusDto;
import de.ityreh.vilicus.finance.internal.web.dto.OverviewDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/** Composes the dashboard data: budget status plus bills due soon. */
@Service
@RequiredArgsConstructor
public class OverviewService {

    static final int UPCOMING_DAYS = 30;

    private final BudgetService budgetService;
    private final BillService billService;

    public OverviewDto overview(YearMonth month) {
        List<BudgetStatusDto> budgets = budgetService.list(month);
        List<BillDto> billList = billService.list();
        LocalDate inThirtyDays = LocalDate.now().plusDays(UPCOMING_DAYS);

        BigDecimal limit = budgets.stream().map(BudgetStatusDto::limitAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal spent = budgets.stream().map(BudgetStatusDto::spent)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<BillDto> upcoming = billList.stream()
                .filter(bill -> bill.state() != BillState.OVERDUE)
                .filter(bill -> !bill.nextDueDate().isAfter(inThirtyDays))
                .toList();
        long overdue = billList.stream().filter(bill -> bill.state() == BillState.OVERDUE).count();

        return new OverviewDto(month.toString(), limit, spent, limit.subtract(spent),
                budgets, upcoming, overdue);
    }
}
