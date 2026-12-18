package de.ityreh.vilicus.finance.internal.web;

import de.ityreh.vilicus.finance.internal.service.BudgetService;
import de.ityreh.vilicus.finance.internal.service.OverviewService;
import de.ityreh.vilicus.finance.internal.web.dto.OverviewDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;

@RestController
@RequestMapping("/finance/overview")
@RequiredArgsConstructor
public class OverviewController {

    private final OverviewService overviewService;

    @GetMapping
    public OverviewDto overview(@RequestParam(required = false) String month) {
        return overviewService.overview(month == null ? YearMonth.now() : BudgetService.parseMonth(month));
    }
}
