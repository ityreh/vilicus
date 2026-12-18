package de.ityreh.vilicus.finance.internal.service;

import de.ityreh.vilicus.finance.api.AccountAccess;
import de.ityreh.vilicus.finance.api.AccountId;
import de.ityreh.vilicus.finance.internal.domain.Account;
import de.ityreh.vilicus.finance.internal.repository.AccountRepository;
import de.ityreh.vilicus.finance.internal.web.dto.NetWorthDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/** Assets (visible account balances) minus liabilities (remaining debt). */
@Service
@RequiredArgsConstructor
public class NetWorthService {

    private final AccountRepository accounts;
    private final AccountAccess accountAccess;
    private final DebtService debtService;
    private final PlanningAccess planningAccess;

    public NetWorthDto netWorth() {
        planningAccess.requireView();
        List<Long> visible = accountAccess.visibleAccounts().stream().map(AccountId::value).toList();
        BigDecimal assets = visible.isEmpty()
                ? BigDecimal.ZERO
                : accounts.findByIdInOrderByCreatedAtDesc(visible).stream()
                        .map(Account::getBalance)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal liabilities = debtService.totalRemaining();
        return new NetWorthDto(assets, liabilities, assets.subtract(liabilities));
    }
}
