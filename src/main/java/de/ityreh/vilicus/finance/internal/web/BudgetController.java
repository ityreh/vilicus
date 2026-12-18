package de.ityreh.vilicus.finance.internal.web;

import de.ityreh.vilicus.finance.internal.service.BudgetService;
import de.ityreh.vilicus.finance.internal.web.dto.BudgetStatusDto;
import de.ityreh.vilicus.finance.internal.web.dto.UpsertBudgetRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/finance/budgets")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    @GetMapping
    public List<BudgetStatusDto> list(@RequestParam(required = false) String month) {
        return budgetService.list(month == null ? YearMonth.now() : BudgetService.parseMonth(month));
    }

    @PutMapping("/{categoryId}")
    public BudgetStatusDto upsert(@PathVariable Long categoryId,
                                  @RequestParam String month,
                                  @Valid @RequestBody UpsertBudgetRequest request) {
        return budgetService.upsert(categoryId, BudgetService.parseMonth(month), request.limitAmount());
    }

    @DeleteMapping("/{categoryId}")
    public ResponseEntity<Void> delete(@PathVariable Long categoryId, @RequestParam String month) {
        budgetService.delete(categoryId, BudgetService.parseMonth(month));
        return ResponseEntity.noContent().build();
    }
}
