package de.ityreh.vilicus.finance.internal.service;

import de.ityreh.vilicus.finance.internal.domain.Debt;
import de.ityreh.vilicus.finance.internal.domain.DebtStatus;
import de.ityreh.vilicus.finance.internal.repository.DebtRepository;
import de.ityreh.vilicus.finance.internal.web.dto.DebtDto;
import de.ityreh.vilicus.finance.internal.web.dto.DebtRequest;
import de.ityreh.vilicus.identity.api.AccessControl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DebtService {

    private final DebtRepository debts;
    private final AccessControl access;
    private final PlanningAccess planningAccess;

    public List<DebtDto> list() {
        planningAccess.requireView();
        LocalDate today = LocalDate.now();
        return debts.findByStatusOrderByName(DebtStatus.ACTIVE).stream()
                .map(debt -> toDto(debt, today))
                .toList();
    }

    @Transactional
    public DebtDto create(DebtRequest request) {
        access.requireAdmin();
        Debt debt = debts.save(Debt.builder()
                .name(request.name().trim())
                .principal(request.principal())
                .annualInterestRate(request.annualInterestRate())
                .monthlyPayment(request.monthlyPayment())
                .startedOn(request.startedOn())
                .createdBy(access.currentMember().value())
                .build());
        return toDto(debt, LocalDate.now());
    }

    @Transactional
    public DebtDto update(Long id, DebtRequest request) {
        access.requireAdmin();
        Debt debt = debts.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Debt not found"));
        debt.setName(request.name().trim());
        debt.setPrincipal(request.principal());
        debt.setAnnualInterestRate(request.annualInterestRate());
        debt.setMonthlyPayment(request.monthlyPayment());
        debt.setStartedOn(request.startedOn());
        return toDto(debts.save(debt), LocalDate.now());
    }

    @Transactional
    public void archive(Long id) {
        access.requireAdmin();
        Debt debt = debts.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Debt not found"));
        debt.archive();
        debts.save(debt);
    }

    /** Sum of remaining balances - used by net worth. Visibility is checked by the caller. */
    public BigDecimal totalRemaining() {
        LocalDate today = LocalDate.now();
        return debts.findByStatusOrderByName(DebtStatus.ACTIVE).stream()
                .map(debt -> toDto(debt, today).remaining())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private DebtDto toDto(Debt debt, LocalDate today) {
        DebtCalculator.Schedule schedule = DebtCalculator.schedule(
                debt.getPrincipal(), debt.getAnnualInterestRate(), debt.getMonthlyPayment(),
                debt.getStartedOn(), today);
        return new DebtDto(debt.getId(), debt.getName(), debt.getPrincipal(),
                debt.getAnnualInterestRate(), debt.getMonthlyPayment(), debt.getStartedOn(),
                schedule.remaining(), schedule.monthsLeft(), schedule.payoffDate(),
                schedule.remaining().signum() == 0);
    }
}
