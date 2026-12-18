package de.ityreh.vilicus.finance.internal.service;

import de.ityreh.vilicus.finance.api.AccountAccess;
import de.ityreh.vilicus.finance.api.AccountAction;
import de.ityreh.vilicus.finance.api.AccountId;
import de.ityreh.vilicus.finance.internal.domain.Bill;
import de.ityreh.vilicus.finance.internal.domain.BillStatus;
import de.ityreh.vilicus.finance.internal.domain.Transaction;
import de.ityreh.vilicus.finance.internal.repository.BillRepository;
import de.ityreh.vilicus.finance.internal.repository.CategoryRepository;
import de.ityreh.vilicus.finance.internal.repository.TransactionRepository;
import de.ityreh.vilicus.finance.internal.support.TextNormalizer;
import de.ityreh.vilicus.finance.internal.web.dto.BillDto;
import de.ityreh.vilicus.finance.internal.web.dto.BillState;
import de.ityreh.vilicus.finance.internal.web.dto.CreateBillRequest;
import de.ityreh.vilicus.identity.api.AccessControl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/**
 * Tracked bills. The paid/overdue state is derived from matching transactions
 * on every read - a bill is never mutated by an import.
 */
@Service
@RequiredArgsConstructor
public class BillService {

    static final BigDecimal MATCH_TOLERANCE = new BigDecimal("0.10");
    static final int MATCH_WINDOW_DAYS = 7;
    static final int DUE_SOON_DAYS = 3;

    private final BillRepository bills;
    private final TransactionRepository transactions;
    private final CategoryRepository categories;
    private final AccountAccess accountAccess;
    private final AccessControl access;
    private final PlanningAccess planningAccess;

    public List<BillDto> list() {
        planningAccess.requireView();
        List<Long> visible = visibleAccountIds();
        LocalDate today = LocalDate.now();
        return bills.findByStatusOrderByNextDueDate(BillStatus.TRACKED).stream()
                .map(bill -> toDto(bill, visible, today))
                .sorted(Comparator.comparing(BillDto::nextDueDate))
                .toList();
    }

    @Transactional
    public BillDto track(CreateBillRequest request) {
        access.requireAdmin();
        if (request.accountId() != null) {
            accountAccess.require(new AccountId(request.accountId()), AccountAction.VIEW);
        }
        if (request.categoryId() != null && !categories.existsById(request.categoryId())) {
            throw new IllegalArgumentException("Category not found");
        }
        Bill bill = bills.save(Bill.builder()
                .name(request.name().trim())
                .accountId(request.accountId())
                .categoryId(request.categoryId())
                .amount(request.amount())
                .cadence(request.cadence())
                .nextDueDate(request.nextDueDate())
                .createdBy(access.currentMember().value())
                .build());
        return toDto(bill, visibleAccountIds(), LocalDate.now());
    }

    @Transactional
    public void archive(Long id) {
        access.requireAdmin();
        Bill bill = bills.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Bill not found"));
        bill.archive();
        bills.save(bill);
    }

    BillDto toDto(Bill bill, List<Long> visible, LocalDate today) {
        List<Long> scope = bill.getAccountId() != null ? List.of(bill.getAccountId()) : visible;
        boolean paid = isPaid(bill, bill.getNextDueDate(), scope);
        LocalDate due = bill.getNextDueDate();
        if (paid) {
            due = bill.getCadence().advance(due);
            int guard = 0;
            while (due.isBefore(today) && isPaid(bill, due, scope) && guard++ < 24) {
                due = bill.getCadence().advance(due);
            }
        }
        BillState state = due.isBefore(today) ? BillState.OVERDUE
                : due.isBefore(today.plusDays(DUE_SOON_DAYS + 1)) ? BillState.DUE
                : BillState.UPCOMING;
        return new BillDto(bill.getId(), bill.getName(), bill.getAmount(), bill.getCadence(),
                due, state, paid, bill.getAccountId(), bill.getCategoryId());
    }

    private boolean isPaid(Bill bill, LocalDate due, List<Long> scope) {
        if (scope.isEmpty()) {
            return false;
        }
        return transactions.findDebitsByAccountIdsInWindow(
                        scope, due.minusDays(MATCH_WINDOW_DAYS), due.plusDays(MATCH_WINDOW_DAYS)).stream()
                .anyMatch(tx -> matches(tx, bill));
    }

    private boolean matches(Transaction tx, Bill bill) {
        if (tx.getAmount() == null || tx.getCounterparty() == null) {
            return false;
        }
        BigDecimal tolerance = bill.getAmount().multiply(MATCH_TOLERANCE);
        if (tx.getAmount().subtract(bill.getAmount()).abs().compareTo(tolerance) > 0) {
            return false;
        }
        String txName = TextNormalizer.normalize(tx.getCounterparty());
        String billName = TextNormalizer.normalize(bill.getName());
        return !billName.isBlank() && (txName.contains(billName) || billName.contains(txName));
    }

    private List<Long> visibleAccountIds() {
        return accountAccess.visibleAccounts().stream().map(AccountId::value).toList();
    }
}
