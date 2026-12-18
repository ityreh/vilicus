package de.ityreh.vilicus.finance.internal.web.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for account details (full response).
 *
 * Used for GET /api/accounts/{id} and POST /api/accounts responses.
 * Includes all account information.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountDto {

    private Long id;

    private Long ownerMemberId;

    private boolean shared;

    private String name;

    private String iban;

    private String type; // AccountType enum as string

    private String currency;

    private BigDecimal balance;

    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;
}
