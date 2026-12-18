package de.ityreh.vilicus.finance.internal.service;

import de.ityreh.vilicus.finance.api.AccountAccess;
import de.ityreh.vilicus.finance.api.AccountAction;
import de.ityreh.vilicus.finance.api.AccountId;
import de.ityreh.vilicus.finance.internal.domain.Goal;
import de.ityreh.vilicus.finance.internal.domain.GoalStatus;
import de.ityreh.vilicus.finance.internal.repository.GoalRepository;
import de.ityreh.vilicus.finance.internal.repository.TransactionRepository;
import de.ityreh.vilicus.finance.internal.web.dto.GoalDto;
import de.ityreh.vilicus.finance.internal.web.dto.GoalRequest;
import de.ityreh.vilicus.identity.api.AccessControl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Household savings goals. Progress is derived from the linked account's
 * transactions since the goal started; ACHIEVED is never stored.
 */
@Service
@RequiredArgsConstructor
public class GoalService {

    private final GoalRepository goals;
    private final TransactionRepository transactions;
    private final AccountAccess accountAccess;
    private final AccessControl access;
    private final PlanningAccess planningAccess;

    public List<GoalDto> list() {
        planningAccess.requireView();
        List<Long> visible = visibleAccountIds();
        return goals.findByStatusOrderByName(GoalStatus.ACTIVE).stream()
                .filter(goal -> visible.contains(goal.getAccountId()))
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public GoalDto create(GoalRequest request) {
        access.requireAdmin();
        accountAccess.require(new AccountId(request.accountId()), AccountAction.VIEW);
        Goal goal = goals.save(Goal.builder()
                .name(request.name().trim())
                .targetAmount(request.targetAmount())
                .targetDate(request.targetDate())
                .accountId(request.accountId())
                .startedOn(LocalDate.now())
                .createdBy(access.currentMember().value())
                .build());
        return toDto(goal);
    }

    @Transactional
    public GoalDto update(Long id, GoalRequest request) {
        access.requireAdmin();
        accountAccess.require(new AccountId(request.accountId()), AccountAction.VIEW);
        Goal goal = goals.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Goal not found"));
        goal.setName(request.name().trim());
        goal.setTargetAmount(request.targetAmount());
        goal.setTargetDate(request.targetDate());
        goal.setAccountId(request.accountId());
        return toDto(goals.save(goal));
    }

    @Transactional
    public void archive(Long id) {
        access.requireAdmin();
        Goal goal = goals.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Goal not found"));
        goal.archive();
        goals.save(goal);
    }

    private GoalDto toDto(Goal goal) {
        BigDecimal progress = transactions.netContributions(goal.getAccountId(), goal.getStartedOn());
        if (progress == null) {
            progress = BigDecimal.ZERO;
        }
        boolean achieved = progress.compareTo(goal.getTargetAmount()) >= 0;
        return new GoalDto(goal.getId(), goal.getName(), goal.getTargetAmount(), goal.getTargetDate(),
                goal.getAccountId(), goal.getStartedOn(), progress, achieved,
                achieved ? "ACHIEVED" : goal.getStatus().name());
    }

    private List<Long> visibleAccountIds() {
        return accountAccess.visibleAccounts().stream().map(AccountId::value).toList();
    }
}
