package de.ityreh.vilicus.finance.internal.web;

import de.ityreh.vilicus.finance.internal.web.dto.ImportPreviewDto;
import de.ityreh.vilicus.finance.internal.web.dto.ImportResultDto;
import de.ityreh.vilicus.finance.internal.service.ImportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * REST controller for transaction import endpoints.
 *
 * All endpoints require an authenticated session.
 * Paths: /api/accounts/{id}/import/*
 */
@RestController
@RequestMapping("/finance/accounts/{accountId}/import")
@RequiredArgsConstructor
@Slf4j
public class TransactionController {

    private final ImportService importService;

    /**
     * Generate import preview from uploaded CAMT.052 file.
     *
     * POST /api/accounts/{accountId}/import/preview
     *
     * Request: multipart/form-data with file field
     * File formats: .xml (CAMT.052)
     * File size: max 25MB
     *
     * Response (200):
     * {
     *   "importId": "uuid-1234",
     *   "fileName": "statement.xml",
     *   "fileFormat": "CAMT.052",
     *   "iban": "DE89370400440532013000",
     *   "openingBalance": 1000.00,
     *   "closingBalance": 1500.00,
     *   "statementDateFrom": "2026-08-01",
     *   "statementDateTo": "2026-08-31",
     *   "newTransactionCount": 15,
     *   "duplicateTransactionCount": 3,
     *   "totalTransactionCount": 18,
     *   "transactionSample": [
     *     {
     *       "txDate": "2026-08-10",
     *       "amount": 100.50,
     *       "direction": "DEBIT",
     *       "description": "Payment to Supplier",
     *       "counterparty": "ACME Corp",
     *       "status": "new"
     *     }
     *   ],
     *   "warnings": [],
     *   "canProceed": true
     * }
     *
     * @param accountId account ID to import to
     * @param file uploaded CAMT.052 XML file
     * @return import preview (200 OK)
     * @throws CamtParseException if file parsing fails (400)
     */
    @PostMapping("/preview")
    public ResponseEntity<ImportPreviewDto> generatePreview(
            @PathVariable Long accountId,
            @RequestParam("file") MultipartFile file) {

        log.info("POST /api/accounts/{}/import/preview - File: {}",
                accountId, file.getOriginalFilename());

        ImportPreviewDto preview = importService.generatePreview(accountId, file);

        log.info("Preview generated: {} new transactions", preview.getNewTransactionCount());

        return ResponseEntity.ok(preview);
    }

    /**
     * Confirm import and save transactions to database.
     *
     * POST /api/accounts/{accountId}/import/confirm
     *
     * Request body:
     * {
     *   "importId": "uuid-1234"
     * }
     *
     * Response (200):
     * {
     *   "importedCount": 15,
     *   "duplicateSkipped": 3,
     *   "statementDateFrom": "2026-08-01",
     *   "statementDateTo": "2026-08-31",
     *   "message": "Successfully imported 15 transactions"
     * }
     *
     * @param accountId account ID to import to
     * @param request confirmation request with importId
     * @return import result (200 OK)
     */
    @PostMapping("/confirm")
    public ResponseEntity<ImportResultDto> confirmImport(
            @PathVariable Long accountId,
            @RequestBody ImportConfirmRequest request) {

        log.info("POST /api/accounts/{}/import/confirm - ImportId: {}",
                accountId, request.getImportId());

        ImportResultDto result = importService.confirmImport(accountId, request.getImportId());

        log.info("Import confirmed: {} transactions imported", result.getImportedCount());

        return ResponseEntity.ok(result);
    }


    /**
     * Request DTO for confirm import endpoint.
     */
    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class ImportConfirmRequest {
        private String importId;
    }
}
