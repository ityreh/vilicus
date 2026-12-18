package de.ityreh.vilicus.finance.internal.service;

import de.ityreh.vilicus.finance.internal.domain.Cadence;
import de.ityreh.vilicus.finance.internal.domain.Transaction;
import de.ityreh.vilicus.finance.internal.web.dto.BillCandidateDto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BillDetectionServiceTest {

    /** detect() is pure, so the collaborators are not needed here. */
    private final BillDetectionService service = new BillDetectionService(null, null, null);
    private final LocalDate today = LocalDate.of(2026, 12, 18);

    private Transaction tx(String counterparty, String date, String amount) {
        LocalDate day = LocalDate.parse(date);
        return Transaction.builder()
                .counterparty(counterparty)
                .txDate(day)
                .amount(new BigDecimal(amount))
                .direction("DEBIT")
                .status("imported")
                .build();
    }

    @Test
    void detectsMonthlySeriesAndPredictsNextDue() {
        List<BillCandidateDto> candidates = service.detect(List.of(
                tx("Netflix", "2026-08-20", "12.99"),
                tx("Netflix", "2026-09-20", "12.99"),
                tx("Netflix", "2026-10-20", "12.99"),
                tx("Netflix", "2026-11-20", "12.99")), today);

        assertEquals(1, candidates.size());
        BillCandidateDto candidate = candidates.get(0);
        assertEquals(Cadence.MONTHLY, candidate.cadence());
        assertEquals(4, candidate.occurrences());
        assertEquals(LocalDate.of(2026, 12, 20), candidate.nextDueDate());
    }

    @Test
    void mapsWeeklyCadence() {
        List<BillCandidateDto> candidates = service.detect(List.of(
                tx("Cleaner", "2026-12-01", "40"),
                tx("Cleaner", "2026-12-08", "40"),
                tx("Cleaner", "2026-12-15", "40")), today);

        assertEquals(1, candidates.size());
        assertEquals(Cadence.WEEKLY, candidates.get(0).cadence());
    }

    @Test
    void rejectsIrregularIntervals() {
        List<BillCandidateDto> candidates = service.detect(List.of(
                tx("Shop", "2026-08-01", "10"),
                tx("Shop", "2026-08-05", "10"),
                tx("Shop", "2026-09-20", "10")), today);

        assertTrue(candidates.isEmpty());
    }

    @Test
    void rejectsAmountOutliers() {
        List<BillCandidateDto> candidates = service.detect(List.of(
                tx("Power", "2026-10-01", "80"),
                tx("Power", "2026-11-01", "80"),
                tx("Power", "2026-12-01", "200")), today);

        assertTrue(candidates.isEmpty());
    }

    @Test
    void ignoresSeriesWithFewerThanThreeOccurrences() {
        assertTrue(service.detect(List.of(
                tx("Once", "2026-11-01", "10"),
                tx("Once", "2026-12-01", "10")), today).isEmpty());
    }

    @Test
    void reportsUnmappableCadenceWithoutNextDue() {
        List<BillCandidateDto> candidates = service.detect(List.of(
                tx("Rare", "2026-09-01", "10"),
                tx("Rare", "2026-10-16", "10"),
                tx("Rare", "2026-11-30", "10")), today);

        assertEquals(1, candidates.size());
        assertNull(candidates.get(0).cadence());
        assertNull(candidates.get(0).nextDueDate());
    }

    @Test
    void ignoresTransactionsWithoutCounterparty() {
        List<Transaction> debits = List.of(
                Transaction.builder().txDate(LocalDate.parse("2026-11-01"))
                        .amount(new BigDecimal("10"))
                        .direction("DEBIT").status("imported").build(),
                tx("Known", "2026-10-01", "10"),
                tx("Known", "2026-11-01", "10"),
                tx("Known", "2026-12-01", "10"));

        List<BillCandidateDto> candidates = service.detect(debits, today);
        assertEquals(1, candidates.size());
        assertEquals("Known", candidates.get(0).counterparty());
    }
}
