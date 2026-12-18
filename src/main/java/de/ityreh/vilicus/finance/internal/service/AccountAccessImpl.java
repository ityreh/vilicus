package de.ityreh.vilicus.finance.internal.service;

import de.ityreh.vilicus.finance.api.AccountAccess;
import de.ityreh.vilicus.finance.api.AccountAction;
import de.ityreh.vilicus.finance.api.AccountId;
import de.ityreh.vilicus.finance.internal.domain.Account;
import de.ityreh.vilicus.finance.internal.exception.ResourceNotFoundException;
import de.ityreh.vilicus.finance.internal.repository.AccountRepository;
import de.ityreh.vilicus.identity.api.AccessControl;
import de.ityreh.vilicus.identity.api.Role;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * The one place that decides which accounts a member may see or manage:
 * admins see everything, adults see shared plus their own accounts, children
 * see only their own.
 */
@Service
public class AccountAccessImpl implements AccountAccess {

    private final AccountRepository accounts;
    private final AccessControl access;

    public AccountAccessImpl(AccountRepository accounts, AccessControl access) {
        this.accounts = accounts;
        this.access = access;
    }

    @Override
    public void require(AccountId accountId, AccountAction action) {
        Account account = accounts.findById(accountId.value())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountId.value()));
        if (!canSee(account)) {
            throw new AccessDeniedException("No access to account " + accountId.value());
        }
    }

    @Override
    public List<AccountId> visibleAccounts() {
        long memberId = access.currentMember().value();
        List<Account> visible = switch (access.currentRole()) {
            case ADMIN -> accounts.findAll();
            case CHILD -> accounts.findByOwnerMemberId(memberId);
            case ADULT -> accounts.findByOwnerMemberIdOrSharedTrue(memberId);
        };
        return visible.stream().map(account -> new AccountId(account.getId())).toList();
    }

    private boolean canSee(Account account) {
        long memberId = access.currentMember().value();
        boolean own = Objects.equals(account.getOwnerMemberId(), memberId);
        return switch (access.currentRole()) {
            case ADMIN -> true;
            case CHILD -> own;
            case ADULT -> account.isShared() || own;
        };
    }
}
