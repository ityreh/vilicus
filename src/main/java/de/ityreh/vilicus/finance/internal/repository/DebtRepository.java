package de.ityreh.vilicus.finance.internal.repository;

import de.ityreh.vilicus.finance.internal.domain.Debt;
import de.ityreh.vilicus.finance.internal.domain.DebtStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DebtRepository extends JpaRepository<Debt, Long> {

    List<Debt> findByStatusOrderByName(DebtStatus status);
}
