package de.ityreh.vilicus.finance.internal.repository;

import de.ityreh.vilicus.finance.internal.domain.Bill;
import de.ityreh.vilicus.finance.internal.domain.BillStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BillRepository extends JpaRepository<Bill, Long> {

    List<Bill> findByStatusOrderByNextDueDate(BillStatus status);
}
