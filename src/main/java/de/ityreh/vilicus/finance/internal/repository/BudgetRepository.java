package de.ityreh.vilicus.finance.internal.repository;

import de.ityreh.vilicus.finance.internal.domain.Budget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    List<Budget> findByYearMonthOrderByCategoryId(LocalDate yearMonth);

    Optional<Budget> findByCategoryIdAndYearMonth(Long categoryId, LocalDate yearMonth);
}
