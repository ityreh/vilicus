package de.ityreh.vilicus.finance.internal.web.dto;

import de.ityreh.vilicus.finance.internal.domain.Cadence;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A detected recurring series that an admin may confirm into a tracked bill. */
public record BillCandidateDto(
        String counterparty,
        BigDecimal amount,
        Cadence cadence,
        int occurrences,
        LocalDate lastSeen,
        LocalDate nextDueDate) {
}
