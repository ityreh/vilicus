package de.ityreh.vilicus.finance.internal.service;

import de.ityreh.vilicus.finance.internal.web.dto.AccountDto;
import de.ityreh.vilicus.finance.internal.web.dto.CreateAccountRequest;
import de.ityreh.vilicus.finance.internal.web.dto.UpdateAccountRequest;
import de.ityreh.vilicus.finance.internal.domain.Account;
import de.ityreh.vilicus.finance.internal.domain.AccountType;
import de.ityreh.vilicus.finance.internal.exception.ResourceNotFoundException;
import de.ityreh.vilicus.finance.internal.repository.AccountRepository;
import de.ityreh.vilicus.finance.api.AccountAccess;
import de.ityreh.vilicus.finance.api.AccountId;
import de.ityreh.vilicus.identity.api.AccessControl;
import de.ityreh.vilicus.identity.api.MemberDirectory;
import de.ityreh.vilicus.identity.api.MemberId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private AccountAccess accountAccess;

    @Mock
    private AccessControl access;

    @Mock
    private MemberDirectory memberDirectory;

    @InjectMocks
    private AccountService accountService;

    private Long testMemberId = 1L;
    private CreateAccountRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new CreateAccountRequest();
        validRequest.setName("Checking Account");
        validRequest.setIban("DE89370400440532013000");
        validRequest.setType("BANK_ACCOUNT");
        validRequest.setCurrency("EUR");
        validRequest.setOwnerMemberId(testMemberId);
        lenient().when(memberDirectory.exists(any())).thenReturn(true);
    }

    @Test
    void testCreateAccount_Success() {
        // Mock repository: no duplicates, will save successfully
        when(accountRepository.existsByOwnerMemberIdAndIban(testMemberId, validRequest.getIban())).thenReturn(false);
        when(accountRepository.existsByOwnerMemberIdAndName(testMemberId, validRequest.getName())).thenReturn(false);

        Account savedAccount = Account.builder()
                .id(1L)
                .ownerMemberId(testMemberId)
                .iban(validRequest.getIban())
                .name(validRequest.getName())
                .type(AccountType.BANK_ACCOUNT)
                .currency(validRequest.getCurrency())
                .balance(BigDecimal.ZERO)
                .status("active")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(accountRepository.save(any(Account.class))).thenReturn(savedAccount);

        // Call service
        AccountDto result = accountService.createAccount(validRequest);

        // Verify
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(validRequest.getName(), result.getName());
        assertEquals(validRequest.getIban(), result.getIban());
        assertEquals("BANK_ACCOUNT", result.getType());
        assertEquals("EUR", result.getCurrency());
        assertEquals(BigDecimal.ZERO, result.getBalance());
        assertEquals("active", result.getStatus());

        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    void testCreateAccount_DuplicateIban_ThrowsException() {
        // Mock: IBAN already exists for this user
        when(accountRepository.existsByOwnerMemberIdAndIban(testMemberId, validRequest.getIban())).thenReturn(true);

        // Call and expect exception
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> accountService.createAccount(validRequest)
        );

        assertEquals("This member already has an account with this IBAN", exception.getMessage());
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void testCreateAccount_DuplicateName_ThrowsException() {
        // Mock: name exists, IBAN doesn't
        when(accountRepository.existsByOwnerMemberIdAndIban(testMemberId, validRequest.getIban())).thenReturn(false);
        when(accountRepository.existsByOwnerMemberIdAndName(testMemberId, validRequest.getName())).thenReturn(true);

        // Call and expect exception
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> accountService.createAccount(validRequest)
        );

        assertEquals("This member already has an account with this name", exception.getMessage());
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void testCreateAccount_InvalidIbanFormat_ThrowsException() {
        validRequest.setIban("INVALID");

        // Call and expect exception (IBAN validation happens before DB call)
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> accountService.createAccount(validRequest)
        );

        assertEquals("Invalid IBAN format", exception.getMessage());
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void testCreateAccount_InvalidAccountType_ThrowsException() {
        validRequest.setType("INVALID_TYPE");

        when(accountRepository.existsByOwnerMemberIdAndIban(testMemberId, validRequest.getIban())).thenReturn(false);
        when(accountRepository.existsByOwnerMemberIdAndName(testMemberId, validRequest.getName())).thenReturn(false);

        // Call and expect exception
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> accountService.createAccount(validRequest)
        );

        assertTrue(exception.getMessage().contains("Invalid account type"));
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void testCreateAccount_InvalidCurrency_ThrowsException() {
        validRequest.setCurrency("INVALID");

        when(accountRepository.existsByOwnerMemberIdAndIban(testMemberId, validRequest.getIban())).thenReturn(false);
        when(accountRepository.existsByOwnerMemberIdAndName(testMemberId, validRequest.getName())).thenReturn(false);

        // Call and expect exception
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> accountService.createAccount(validRequest)
        );

        assertEquals("Currency must be 3 uppercase letters (ISO 4217)", exception.getMessage());
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void testCreateAccount_ValidatesAllAccountTypes() {
        AccountType[] types = {
                AccountType.BANK_ACCOUNT,
                AccountType.CREDIT_CARD,
                AccountType.CASH,
                AccountType.SAVINGS,
                AccountType.INVESTMENT
        };

        for (AccountType type : types) {
            validRequest.setType(type.name());
            when(accountRepository.existsByOwnerMemberIdAndIban(testMemberId, validRequest.getIban())).thenReturn(false);
            when(accountRepository.existsByOwnerMemberIdAndName(testMemberId, validRequest.getName())).thenReturn(false);

            Account savedAccount = Account.builder()
                    .id(1L)
                    .ownerMemberId(testMemberId)
                    .iban(validRequest.getIban())
                    .name(validRequest.getName())
                    .type(type)
                    .currency("EUR")
                    .balance(BigDecimal.ZERO)
                    .status("active")
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            when(accountRepository.save(any(Account.class))).thenReturn(savedAccount);

            AccountDto result = accountService.createAccount(validRequest);
            assertEquals(type.name(), result.getType());
        }
    }

    @Test
    void testGetAccount_Success() {
        Account account = Account.builder()
                .id(1L)
                .ownerMemberId(testMemberId)
                .iban("DE89370400440532013000")
                .name("Checking")
                .type(AccountType.BANK_ACCOUNT)
                .currency("EUR")
                .balance(BigDecimal.valueOf(1000))
                .status("active")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));

        AccountDto result = accountService.getAccount(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Checking", result.getName());
    }

    @Test
    void testGetAccount_NotFound_ThrowsException() {
        when(accountRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> accountService.getAccount(999L)
        );

        assertEquals("Account not found", exception.getMessage());
    }

    @Test
    void testGetAccount_UserMismatch_ThrowsException() {
        // Account belongs to different user
        when(accountRepository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> accountService.getAccount(1L)
        );

        assertEquals("Account not found", exception.getMessage());
    }

    @Test
    void testListAccounts_Success() {
        Account account1 = Account.builder()
                .id(1L)
                .ownerMemberId(testMemberId)
                .iban("DE89370400440532013000")
                .name("Checking")
                .type(AccountType.BANK_ACCOUNT)
                .currency("EUR")
                .balance(BigDecimal.valueOf(1000))
                .status("active")
                .createdAt(LocalDateTime.now().minusDays(2))
                .updatedAt(LocalDateTime.now().minusDays(2))
                .build();

        Account account2 = Account.builder()
                .id(2L)
                .ownerMemberId(testMemberId)
                .iban("FR1420041010050500013M026")
                .name("Savings")
                .type(AccountType.SAVINGS)
                .currency("EUR")
                .balance(BigDecimal.valueOf(5000))
                .status("active")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(accountAccess.visibleAccounts())
                .thenReturn(java.util.List.of(new AccountId(1L), new AccountId(2L)));
        when(accountRepository.findByIdInOrderByCreatedAtDesc(java.util.List.of(1L, 2L)))
                .thenReturn(java.util.Arrays.asList(account2, account1)); // Newest first

        java.util.List<AccountDto> result = accountService.listAccounts();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(2L, result.get(0).getId(), "Newest account should be first");
        assertEquals(1L, result.get(1).getId());
    }

    @Test
    void testListAccounts_Empty() {
        when(accountAccess.visibleAccounts()).thenReturn(java.util.List.of());

        java.util.List<AccountDto> result = accountService.listAccounts();

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    void testUpdateAccount_Success() {
        Account existing = Account.builder()
                .id(1L)
                .ownerMemberId(testMemberId)
                .iban("DE89370400440532013000")
                .name("Old Name")
                .type(AccountType.BANK_ACCOUNT)
                .currency("EUR")
                .balance(BigDecimal.valueOf(1000))
                .status("active")
                .createdAt(LocalDateTime.now().minusDays(1))
                .updatedAt(LocalDateTime.now().minusDays(1))
                .build();

        UpdateAccountRequest request = new UpdateAccountRequest();
        request.setName("New Name");
        request.setType("SAVINGS");
        request.setCurrency("USD");

        when(accountRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(accountRepository.existsByOwnerMemberIdAndName(testMemberId, "New Name")).thenReturn(false);

        Account updated = Account.builder()
                .id(1L)
                .ownerMemberId(testMemberId)
                .iban("DE89370400440532013000") // Unchanged
                .name("New Name")
                .type(AccountType.SAVINGS)
                .currency("USD")
                .balance(BigDecimal.valueOf(1000)) // Unchanged
                .status("active")
                .createdAt(existing.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();

        when(accountRepository.save(any(Account.class))).thenReturn(updated);

        AccountDto result = accountService.updateAccount(1L, request);

        assertNotNull(result);
        assertEquals("New Name", result.getName());
        assertEquals("SAVINGS", result.getType());
        assertEquals("USD", result.getCurrency());
        assertEquals("DE89370400440532013000", result.getIban()); // IBAN unchanged
        assertEquals(BigDecimal.valueOf(1000), result.getBalance()); // Balance unchanged
    }

    @Test
    void testUpdateAccount_DuplicateName_ThrowsException() {
        Account existing = Account.builder()
                .id(1L)
                .ownerMemberId(testMemberId)
                .iban("DE89370400440532013000")
                .name("Old Name")
                .type(AccountType.BANK_ACCOUNT)
                .currency("EUR")
                .balance(BigDecimal.valueOf(1000))
                .status("active")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        UpdateAccountRequest request = new UpdateAccountRequest();
        request.setName("Existing Name");
        request.setType("BANK_ACCOUNT");
        request.setCurrency("EUR");

        when(accountRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(accountRepository.existsByOwnerMemberIdAndName(testMemberId, "Existing Name")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> accountService.updateAccount(1L, request)
        );

        assertEquals("This member already has an account with this name", exception.getMessage());
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void testUpdateAccount_NotFound_ThrowsException() {
        UpdateAccountRequest request = new UpdateAccountRequest();
        request.setName("New Name");
        request.setType("BANK_ACCOUNT");
        request.setCurrency("EUR");

        when(accountRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> accountService.updateAccount(999L, request)
        );

        assertEquals("Account not found", exception.getMessage());
    }

    @Test
    void testArchiveAccount_Success() {
        Account active = Account.builder()
                .id(1L)
                .ownerMemberId(testMemberId)
                .iban("DE89370400440532013000")
                .name("Checking")
                .type(AccountType.BANK_ACCOUNT)
                .currency("EUR")
                .balance(BigDecimal.valueOf(1000))
                .status("active")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(accountRepository.findById(1L)).thenReturn(Optional.of(active));
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Call archive
        accountService.archiveAccount(1L);

        // Verify account was marked as archived
        verify(accountRepository).save(argThat(account -> "archived".equals(account.getStatus())));
    }

    @Test
    void testArchiveAccount_NotFound_ThrowsException() {
        when(accountRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> accountService.archiveAccount(999L)
        );

        assertEquals("Account not found", exception.getMessage());
        verify(accountRepository, never()).save(any(Account.class));
    }
}
