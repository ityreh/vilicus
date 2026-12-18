package de.ityreh.vilicus.finance.internal.web;

import de.ityreh.vilicus.finance.internal.web.dto.BulkRecategorizeRequest;
import de.ityreh.vilicus.finance.internal.web.dto.BulkRecategorizeResponseDto;
import de.ityreh.vilicus.finance.internal.web.dto.TransactionDto;
import de.ityreh.vilicus.finance.internal.web.dto.UpdateTransactionCategoryRequest;
import de.ityreh.vilicus.finance.internal.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for transaction category management.
 *
 * All endpoints require an authenticated session.
 * Paths: /api/transactions/*
 */
@RestController
@RequestMapping("/finance/transactions")
@RequiredArgsConstructor
@Slf4j
public class TransactionCategoryController {

    private final TransactionService transactionService;

    /**
     * Update category for a single transaction.
     *
     * PUT /api/transactions/{id}/category
     *
     * Mutable fields: categoryId (status automatically changes to "categorized")
     * Immutable fields: txId, txDate, amount, direction, description, counterparty
     *
     * Request body:
     * {
     *   "categoryId": 5
     * }
     *
     * Response (200):
     * {
     *   "id": 1,
     *   "accountId": 1,
     *   "txId": "TXN-001",
     *   "txDate": "2026-08-10",
     *   "amount": 100.50,
     *   "direction": "DEBIT",
     *   "description": "Invoice Payment",
     *   "counterparty": "Supplier A",
     *   "categoryId": 5,
     *   "status": "categorized",
     *   ...
     * }
     *
     * @param accountId account ID (for verification)
     * @param id transaction ID to categorize
     * @param request update request with categoryId
     * @return updated transaction (200 OK) or 404/400 on error
     * @throws ResourceNotFoundException if transaction not found
     */
    @PutMapping("/{id}/category")
    public ResponseEntity<TransactionDto> updateCategory(
            @RequestParam Long accountId,
            @PathVariable Long id,
            @Valid @RequestBody UpdateTransactionCategoryRequest request) {

        log.info("PUT /api/transactions/{}/category - AccountId: {}, CategoryId: {}",
                id, accountId, request.getCategoryId());


        TransactionDto updatedTransaction = transactionService.updateTransactionCategory(
                accountId, id, request.getCategoryId());

        log.info("Transaction {} categorized as {} - status changed to 'categorized'",
                id, request.getCategoryId());

        return ResponseEntity.ok(updatedTransaction);
    }

    /**
     * Bulk update categories for multiple transactions.
     *
     * POST /api/transactions/recategorize
     *
     * Request body:
     * {
     *   "transactionIds": [1, 2, 3, 4, 5],
     *   "categoryId": 5
     * }
     *
     * Response (200):
     * {
     *   "updatedCount": 5,
     *   "categoryId": 5,
     *   "message": "Successfully categorized 5 transactions"
     * }
     *
     * @param accountId account ID (for verification)
     * @param request bulk recategorize request
     * @return result summary (200 OK)
     */
    @PostMapping("/recategorize")
    public ResponseEntity<BulkRecategorizeResponseDto> bulkRecategorize(
            @RequestParam Long accountId,
            @Valid @RequestBody BulkRecategorizeRequest request) {

        log.info("POST /api/transactions/recategorize - AccountId: {}, " +
                        "TransactionCount: {}, CategoryId: {}",
                accountId, request.getTransactionIds().size(),
                request.getCategoryId());


        int updatedCount = transactionService.bulkUpdateCategory(
                accountId, request.getTransactionIds(), request.getCategoryId());

        BulkRecategorizeResponseDto response = BulkRecategorizeResponseDto.builder()
                .updatedCount(updatedCount)
                .categoryId(request.getCategoryId())
                .message(String.format("Successfully categorized %d transactions", updatedCount))
                .build();

        log.info("Bulk categorization completed: {} transactions updated", updatedCount);

        return ResponseEntity.ok(response);
    }

}
