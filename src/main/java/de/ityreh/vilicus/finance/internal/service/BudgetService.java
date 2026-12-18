package de.ityreh.vilicus.finance.internal.service;

import de.ityreh.vilicus.finance.api.AccountAccess;
import de.ityreh.vilicus.finance.api.AccountId;
import de.ityreh.vilicus.finance.internal.domain.Budget;
import de.ityreh.vilicus.finance.internal.domain.Category;
import de.ityreh.vilicus.finance.internal.repository.BudgetRepository;
import de.ityreh.vilicus.finance.internal.repository.CategoryRepository;
import de.ityreh.vilicus.finance.internal.repository.TransactionRepository;
import de.ityreh.vilicus.finance.internal.web.dto.BudgetStatusDto;
import de.ityreh.vilicus.identity.api.AccessControl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Monthly spending limits. Management is admin-only; the status view is for
 * adults and admins - children have no household planning view.
 */
@Service
@RequiredArgsConstructor
public class BudgetService {

    private final BudgetRepository budgets;
    private final CategoryRepository categories;
    private final TransactionRepository transactions;
    private final AccountAccess accountAccess;
    private final AccessControl access;
    private final PlanningAccess planningAccess;

    public List<BudgetStatusDto> list(YearMonth month) {
        planningAccess.requireView();
        Map<Long, String> names = categoryNames();
        List<Long> visible = visibleAccountIds();
        return budgets.findByYearMonthOrderByCategoryId(month.atDay(1)).stream()
                .map(budget -> toStatus(budget, names, visible))
                .toList();
    }

    @Transactional
    public BudgetStatusDto upsert(Long categoryId, YearMonth month, BigDecimal limitAmount) {
        access.requireAdmin();
        Category category = categories.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        Budget budget = budgets.findByCategoryIdAndYearMonth(categoryId, month.atDay(1))
                .orElseGet(() -> Budget.builder()
                        .categoryId(categoryId)
                        .yearMonth(month.atDay(1))
                        .createdBy(access.currentMember().value())
                        .build());
        budget.setLimitAmount(limitAmount);
        Budget saved = budgets.save(budget);
        return toStatus(saved, Map.of(category.getId(), category.getName()), visibleAccountIds());
    }

    @Transactional
    public void delete(Long categoryId, YearMonth month) {
        access.requireAdmin();
        budgets.findByCategoryIdAndYearMonth(categoryId, month.atDay(1))
                .ifPresent(budgets::delete);
    }

    /** YYYY-MM, rejected as a bad request otherwise. */
    public static YearMonth parseMonth(String month) {
        try {
            return YearMonth.parse(month);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("month must have the format YYYY-MM");
        }
    }

    private List<Long> visibleAccountIds() {
        return accountAccess.visibleAccounts().stream().map(AccountId::value).toList();
    }

    private Map<Long, String> categoryNames() {
        return categories.findAll().stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));
    }

    private BudgetStatusDto toStatus(Budget budget, Map<Long, String> names, List<Long> visible) {
        BigDecimal spent = visible.isEmpty()
                ? BigDecimal.ZERO
                : transactions.sumDebitsByAccountsAndCategory(visible, budget.getCategoryId(),
                        budget.getYearMonth(), budget.getYearMonth().plusMonths(1).minusDays(1));
        return new BudgetStatusDto(
                budget.getCategoryId(),
                names.getOrDefault(budget.getCategoryId(), "?"),
                budget.getLimitAmount(),
                spent,
                budget.getLimitAmount().subtract(spent));
    }
}
