package de.ityreh.vilicus.finance.internal.web;

import de.ityreh.vilicus.finance.internal.service.AccountService;
import de.ityreh.vilicus.finance.internal.web.dto.AccountDto;
import de.ityreh.vilicus.finance.internal.web.dto.CreateAccountRequest;
import de.ityreh.vilicus.finance.internal.web.dto.UpdateAccountRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Account endpoints. Authorization lives in the service layer - controllers
 * only translate HTTP.
 */
@RestController
@RequestMapping("/finance/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<AccountDto> create(@Valid @RequestBody CreateAccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.createAccount(request));
    }

    @GetMapping
    public List<AccountDto> list() {
        return accountService.listAccounts();
    }

    @GetMapping("/{id}")
    public AccountDto get(@PathVariable Long id) {
        return accountService.getAccount(id);
    }

    @PutMapping("/{id}")
    public AccountDto update(@PathVariable Long id, @Valid @RequestBody UpdateAccountRequest request) {
        return accountService.updateAccount(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> archive(@PathVariable Long id) {
        accountService.archiveAccount(id);
        return ResponseEntity.noContent().build();
    }
}
