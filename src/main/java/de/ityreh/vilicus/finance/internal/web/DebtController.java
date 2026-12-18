package de.ityreh.vilicus.finance.internal.web;

import de.ityreh.vilicus.finance.internal.service.DebtService;
import de.ityreh.vilicus.finance.internal.web.dto.DebtDto;
import de.ityreh.vilicus.finance.internal.web.dto.DebtRequest;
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

@RestController
@RequestMapping("/finance/debts")
@RequiredArgsConstructor
public class DebtController {

    private final DebtService debtService;

    @GetMapping
    public List<DebtDto> list() {
        return debtService.list();
    }

    @PostMapping
    public ResponseEntity<DebtDto> create(@Valid @RequestBody DebtRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(debtService.create(request));
    }

    @PutMapping("/{id}")
    public DebtDto update(@PathVariable Long id, @Valid @RequestBody DebtRequest request) {
        return debtService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> archive(@PathVariable Long id) {
        debtService.archive(id);
        return ResponseEntity.noContent().build();
    }
}
