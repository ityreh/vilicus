package de.ityreh.vilicus.finance.internal.service;

import de.ityreh.vilicus.finance.api.AccountAccess;
import de.ityreh.vilicus.finance.api.AccountAction;
import de.ityreh.vilicus.finance.api.AccountId;
import de.ityreh.vilicus.finance.internal.domain.Account;
import de.ityreh.vilicus.finance.internal.domain.AccountType;
import de.ityreh.vilicus.finance.internal.exception.ResourceNotFoundException;
import de.ityreh.vilicus.finance.internal.repository.AccountRepository;
import de.ityreh.vilicus.finance.internal.web.dto.AccountDto;
import de.ityreh.vilicus.finance.internal.web.dto.CreateAccountRequest;
import de.ityreh.vilicus.finance.internal.web.dto.UpdateAccountRequest;
import de.ityreh.vilicus.identity.api.AccessControl;
import de.ityreh.vilicus.identity.api.MemberDirectory;
import de.ityreh.vilicus.identity.api.MemberId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Account operations. Creation is admin-only; reading and managing go through
 * {@link AccountAccess}, which owns the visibility rules.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AccountService {

    private final AccountRepository accountRepository;
    private final AccountAccess accountAccess;
    private final AccessControl access;
    private final MemberDirectory memberDirectory;

    @Transactional
    public AccountDto createAccount(CreateAccountRequest request) {
        access.requireAdmin();
        log.debug("Creating account for member {} with IBAN: {}", request.getOwnerMemberId(), request.getIban());

        if (!memberDirectory.exists(new MemberId(request.getOwnerMemberId()))) {
            throw new IllegalArgumentException("Owner member does not exist");
        }
        if (!isValidIbanFormat(request.getIban())) {
            throw new IllegalArgumentException("Invalid IBAN format");
        }
        if (accountRepository.existsByOwnerMemberIdAndIban(request.getOwnerMemberId(), request.getIban())) {
            throw new IllegalArgumentException("This member already has an account with this IBAN");
        }
        if (accountRepository.existsByOwnerMemberIdAndName(request.getOwnerMemberId(), request.getName())) {
            throw new IllegalArgumentException("This member already has an account with this name");
        }
        AccountType accountType = parseType(request.getType());
        requireCurrency(request.getCurrency());

        Account saved = accountRepository.save(Account.builder()
                .ownerMemberId(request.getOwnerMemberId())
                .shared(Boolean.TRUE.equals(request.getShared()))
                .iban(request.getIban())
                .name(request.getName())
                .type(accountType)
                .currency(request.getCurrency())
                .balance(BigDecimal.ZERO)
                .status("active")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());
        log.info("Account created: ID={} owner={}", saved.getId(), saved.getOwnerMemberId());
        return mapToDto(saved);
    }

    @Transactional(readOnly = true)
    public AccountDto getAccount(Long accountId) {
        accountAccess.require(new AccountId(accountId), AccountAction.VIEW);
        return mapToDto(load(accountId));
    }

    @Transactional(readOnly = true)
    public List<AccountDto> listAccounts() {
        List<Long> visible = accountAccess.visibleAccounts().stream().map(AccountId::value).toList();
        if (visible.isEmpty()) {
            return List.of();
        }
        return accountRepository.findByIdInOrderByCreatedAtDesc(visible).stream()
                .map(this::mapToDto)
                .toList();
    }

    @Transactional
    public AccountDto updateAccount(Long accountId, UpdateAccountRequest request) {
        accountAccess.require(new AccountId(accountId), AccountAction.MANAGE);
        Account account = load(accountId);

        AccountType accountType = parseType(request.getType());
        requireCurrency(request.getCurrency());
        if (!account.getName().equals(request.getName())
                && accountRepository.existsByOwnerMemberIdAndName(account.getOwnerMemberId(), request.getName())) {
            throw new IllegalArgumentException("This member already has an account with this name");
        }

        account.setName(request.getName());
        account.setType(accountType);
        account.setCurrency(request.getCurrency());
        if (request.getShared() != null) {
            account.setShared(request.getShared());
        }
        account.setUpdatedAt(LocalDateTime.now());
        return mapToDto(accountRepository.save(account));
    }

    @Transactional
    public void archiveAccount(Long accountId) {
        accountAccess.require(new AccountId(accountId), AccountAction.MANAGE);
        Account account = load(accountId);
        account.archive();
        accountRepository.save(account);
        log.info("Account archived: ID={}", accountId);
    }

    private Account load(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
    }

    private AccountType parseType(String type) {
        try {
            return AccountType.valueOf(type);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid account type: " + type);
        }
    }

    private void requireCurrency(String currency) {
        if (currency == null || !currency.matches("^[A-Z]{3}$")) {
            throw new IllegalArgumentException("Currency must be 3 uppercase letters (ISO 4217)");
        }
    }

    private boolean isValidIbanFormat(String iban) {
        if (iban == null || iban.length() < 15 || iban.length() > 34) {
            return false;
        }
        return iban.matches("^[A-Z]{2}[0-9]{2}[A-Z0-9]{1,30}$");
    }

    private AccountDto mapToDto(Account account) {
        return AccountDto.builder()
                .id(account.getId())
                .ownerMemberId(account.getOwnerMemberId())
                .shared(account.isShared())
                .name(account.getName())
                .iban(account.getIban())
                .type(account.getType().name())
                .currency(account.getCurrency())
                .balance(account.getBalance())
                .status(account.getStatus())
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .build();
    }
}
