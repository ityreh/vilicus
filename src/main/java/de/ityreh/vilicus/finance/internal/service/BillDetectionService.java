package de.ityreh.vilicus.finance.internal.service;

import de.ityreh.vilicus.finance.api.AccountAccess;
import de.ityreh.vilicus.finance.api.AccountId;
import de.ityreh.vilicus.finance.internal.domain.Cadence;
import de.ityreh.vilicus.finance.internal.domain.Transaction;
import de.ityreh.vilicus.finance.internal.repository.TransactionRepository;
import de.ityreh.vilicus.finance.internal.support.TextNormalizer;
import de.ityreh.vilicus.finance.internal.web.dto.BillCandidateDto;
import de.ityreh.vilicus.identity.api.AccessControl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Detects recurring payment series in imported DEBIT transactions: at least
 * three occurrences with a stable interval (±3 days around the median) and a
 * stable amount (±10% around the median). Pure logic - takes the transactions
 * as input so it can be unit tested.
 */
@Service
@RequiredArgsConstructor
public class BillDetectionService {

    static final int MIN_OCCURRENCES = 3;
    static final long INTERVAL_TOLERANCE_DAYS = 3;
    static final BigDecimal AMOUNT_TOLERANCE = new BigDecimal("0.10");

    private final TransactionRepository transactions;
    private final AccountAccess accountAccess;
    private final AccessControl access;

    public List<BillCandidateDto> candidates() {
        access.requireAdmin();
        List<Long> visible = accountAccess.visibleAccounts().stream().map(AccountId::value).toList();
        if (visible.isEmpty()) {
            return List.of();
        }
        return detect(transactions.findDebitsByAccountIds(visible), LocalDate.now());
    }

    public List<BillCandidateDto> detect(List<Transaction> debits, LocalDate today) {
        Map<String, List<Transaction>> byCounterparty = debits.stream()
                .filter(tx -> tx.getCounterparty() != null && !tx.getCounterparty().isBlank())
                .filter(tx -> tx.getTxDate() != null && tx.getAmount() != null)
                .collect(Collectors.groupingBy(tx -> TextNormalizer.normalize(tx.getCounterparty())));

        List<BillCandidateDto> candidates = new ArrayList<>();
        for (List<Transaction> group : byCounterparty.values()) {
            List<Transaction> series = group.stream()
                    .sorted(Comparator.comparing(Transaction::getTxDate))
                    .toList();
            if (series.size() < MIN_OCCURRENCES || !hasStableInterval(series) || !hasStableAmount(series)) {
                continue;
            }
            long medianInterval = medianInterval(series);
            BigDecimal medianAmount = medianAmount(series);
            Cadence cadence = Cadence.fromMedianInterval(medianInterval);
            LocalDate lastSeen = series.get(series.size() - 1).getTxDate();
            LocalDate nextDue = nextDue(cadence, lastSeen, today);
            candidates.add(new BillCandidateDto(
                    series.get(series.size() - 1).getCounterparty(),
                    medianAmount, cadence, series.size(), lastSeen, nextDue));
        }
        candidates.sort(Comparator.comparing(BillCandidateDto::nextDueDate,
                Comparator.nullsLast(Comparator.naturalOrder())));
        return candidates;
    }

    private boolean hasStableInterval(List<Transaction> series) {
        long median = medianInterval(series);
        return intervals(series).stream().allMatch(days -> Math.abs(days - median) <= INTERVAL_TOLERANCE_DAYS);
    }

    private boolean hasStableAmount(List<Transaction> series) {
        BigDecimal median = medianAmount(series);
        if (median.signum() <= 0) {
            return false;
        }
        BigDecimal tolerance = median.multiply(AMOUNT_TOLERANCE);
        return series.stream()
                .allMatch(tx -> tx.getAmount().subtract(median).abs().compareTo(tolerance) <= 0);
    }

    private List<Long> intervals(List<Transaction> series) {
        List<Long> intervals = new ArrayList<>();
        for (int i = 1; i < series.size(); i++) {
            intervals.add(ChronoUnit.DAYS.between(series.get(i - 1).getTxDate(), series.get(i).getTxDate()));
        }
        return intervals;
    }

    private long medianInterval(List<Transaction> series) {
        List<Long> sorted = intervals(series).stream().sorted().toList();
        return sorted.get(sorted.size() / 2);
    }

    private BigDecimal medianAmount(List<Transaction> series) {
        List<BigDecimal> sorted = series.stream().map(Transaction::getAmount).sorted().toList();
        return sorted.get(sorted.size() / 2);
    }

    private LocalDate nextDue(Cadence cadence, LocalDate lastSeen, LocalDate today) {
        if (cadence == null) {
            return null;
        }
        LocalDate next = cadence.advance(lastSeen);
        while (next.isBefore(today)) {
            next = cadence.advance(next);
        }
        return next;
    }
}
