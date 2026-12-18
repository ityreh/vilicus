package de.ityreh.vilicus.finance;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.ityreh.vilicus.finance.internal.domain.Transaction;
import de.ityreh.vilicus.finance.internal.repository.AccountRepository;
import de.ityreh.vilicus.finance.internal.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Account visibility (admin / adult / child) and IDOR protection against a
 * real database and the real security configuration.
 */
@SpringBootTest(properties = {
        "spring.liquibase.enabled=true",
        "spring.jpa.hibernate.ddl-auto=none"
})
@AutoConfigureMockMvc
@Testcontainers
class FinanceApiIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:18-alpine")
            .withDatabaseName("vilicus")
            .withUsername("postgres")
            .withPassword("postgres");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private MockMvc mvc;
    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private AccountRepository accountRepository;
    private final ObjectMapper json = new ObjectMapper();

    private static MockHttpSession adminSession;
    private static MockHttpSession adultSession;
    private static MockHttpSession childSession;
    private static long adminId;
    private static long adultId;
    private static long childId;
    private static long sharedAccountId;
    private static long adultAccountId;
    private static long childAccountId;
    private static boolean initialized;

    @BeforeEach
    void setUpHousehold() throws Exception {
        if (initialized) {
            return;
        }
        MvcResult setup = mvc.perform(post("/setup").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"householdName":"Finance Home","displayName":"Admin",
                                 "email":"admin@finance.local","password":"Secret123!"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        adminSession = (MockHttpSession) setup.getRequest().getSession(false);
        adminId = json.readTree(setup.getResponse().getContentAsString()).get("id").asLong();

        adultSession = inviteAndAccept("adult@finance.local", "ADULT", "Adult One", "Adultpass123");
        childSession = inviteAndAccept("kid@finance.local", "CHILD", "Kid One", "Kidpass123");
        adultId = memberId("adult@finance.local");
        childId = memberId("kid@finance.local");

        sharedAccountId = createAccount(adminId, "Shared Checking", "DE89370400440532013000", true);
        adultAccountId = createAccount(adultId, "Adult Private", "FR1420041010050500013M026", false);
        childAccountId = createAccount(childId, "Kid Allowance", "GB29NWBK60161331926819", false);
        initialized = true;
    }

    private MockHttpSession inviteAndAccept(String email, String role, String displayName, String password)
            throws Exception {
        MvcResult invite = mvc.perform(post("/invites").with(csrf()).session(adminSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"role\":\"" + role + "\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String token = json.readTree(invite.getResponse().getContentAsString()).get("token").asText();

        MvcResult accept = mvc.perform(post("/invites/" + token + "/accept").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"displayName\":\"" + displayName + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        return (MockHttpSession) accept.getRequest().getSession(false);
    }

    private long memberId(String email) throws Exception {
        MvcResult result = mvc.perform(get("/members").session(adminSession))
                .andExpect(status().isOk())
                .andReturn();
        for (JsonNode member : json.readTree(result.getResponse().getContentAsString())) {
            if (member.get("email").asText().equals(email)) {
                return member.get("id").asLong();
            }
        }
        throw new IllegalStateException("member not found: " + email);
    }

    private long createAccount(long ownerMemberId, String name, String iban, boolean shared) throws Exception {
        MvcResult result = mvc.perform(post("/finance/accounts").with(csrf()).session(adminSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"%s","iban":"%s","type":"BANK_ACCOUNT","currency":"EUR",
                                 "ownerMemberId":%d,"shared":%s}
                                """.formatted(name, iban, ownerMemberId, shared)))
                .andExpect(status().isCreated())
                .andReturn();
        return json.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private Set<Long> visibleAccountIds(MockHttpSession session) throws Exception {
        MvcResult result = mvc.perform(get("/finance/accounts").session(session))
                .andExpect(status().isOk())
                .andReturn();
        Set<Long> ids = new HashSet<>();
        for (JsonNode account : json.readTree(result.getResponse().getContentAsString())) {
            ids.add(account.get("id").asLong());
        }
        return ids;
    }

    @Test
    void visibilityFollowsHouseholdRules() throws Exception {
        assertEquals(Set.of(sharedAccountId, adultAccountId, childAccountId), visibleAccountIds(adminSession),
                "admin sees every account");
        assertEquals(Set.of(sharedAccountId, adultAccountId), visibleAccountIds(adultSession),
                "adult sees shared + own, not another member's private account");
        assertEquals(Set.of(childAccountId), visibleAccountIds(childSession),
                "child sees only their own account, not shared ones");
    }

    @Test
    void adultCannotTouchAnotherMembersPrivateAccount() throws Exception {
        mvc.perform(get("/finance/accounts/" + childAccountId).session(adultSession))
                .andExpect(status().isForbidden());
        mvc.perform(put("/finance/accounts/" + childAccountId).with(csrf()).session(adultSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Hijacked\",\"type\":\"BANK_ACCOUNT\",\"currency\":\"EUR\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void childCannotSeeSharedAccount() throws Exception {
        mvc.perform(get("/finance/accounts/" + sharedAccountId).session(childSession))
                .andExpect(status().isForbidden());
    }

    @Test
    void onlyAdminCreatesAccounts() throws Exception {
        mvc.perform(post("/finance/accounts").with(csrf()).session(adultSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Sneaky","iban":"NL91ABNA0417164300","type":"BANK_ACCOUNT",
                                 "currency":"EUR","ownerMemberId":%d}
                                """.formatted(adultId)))
                .andExpect(status().isForbidden());
    }

    @Test
    void adultCanReadOwnAccount() throws Exception {
        MvcResult result = mvc.perform(get("/finance/accounts/" + adultAccountId).session(adultSession))
                .andExpect(status().isOk())
                .andReturn();
        assertTrue(result.getResponse().getContentAsString().contains("Adult Private"));
        assertFalse(result.getResponse().getContentAsString().contains("Hijacked"));
    }

    private void addTransaction(long accountId, LocalDate day, String amount, String counterparty, Long categoryId) {
        transactionRepository.saveAndFlush(Transaction.builder()
                .accountId(accountId)
                .txDate(day)
                .amount(new BigDecimal(amount))
                .direction("DEBIT")
                .status("imported")
                .description(counterparty)
                .counterparty(counterparty)
                .categoryId(categoryId)
                .build());
    }

    private JsonNode getJson(String path, MockHttpSession session) throws Exception {
        MvcResult result = mvc.perform(get(path).session(session))
                .andExpect(status().isOk())
                .andReturn();
        return json.readTree(result.getResponse().getContentAsString());
    }

    @Test
    void budgetsAreAdminManagedAndSumVisibleAccounts() throws Exception {
        String month = YearMonth.now().toString();
        addTransaction(adultAccountId, LocalDate.now(), "50.00", "Rewe", 1L);

        // admin sets a limit (category 1 is a seeded default)
        mvc.perform(put("/finance/budgets/1").param("month", month).with(csrf()).session(adminSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"limitAmount\":100}"))
                .andExpect(status().isOk());

        // adult sees the spent amount from their own account
        JsonNode budgets = getJson("/finance/budgets?month=" + month, adultSession);
        JsonNode groceries = budgets.get(0);
        assertEquals(0, groceries.get("spent").decimalValue().compareTo(new BigDecimal("50.00")));
        assertEquals(0, groceries.get("remaining").decimalValue().compareTo(new BigDecimal("50.00")));

        // adult cannot change it, child cannot see it
        mvc.perform(put("/finance/budgets/1").param("month", month).with(csrf()).session(adultSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"limitAmount\":999}"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/finance/budgets").param("month", month).session(childSession))
                .andExpect(status().isForbidden());

        // overview aggregates the same numbers
        JsonNode overview = getJson("/finance/overview?month=" + month, adminSession);
        assertEquals(0, overview.get("limitTotal").decimalValue().compareTo(new BigDecimal("100.00")));
        assertEquals(0, overview.get("spentTotal").decimalValue().compareTo(new BigDecimal("50.00")));
    }

    @Test
    void billsAreDetectedConfirmedAndArchived() throws Exception {
        for (int i = 3; i >= 1; i--) {
            addTransaction(sharedAccountId, LocalDate.now().minusMonths(i), "25.00", "StreamCo", null);
        }

        JsonNode candidates = getJson("/finance/bills/candidates", adminSession);
        assertEquals(1, candidates.size());
        JsonNode candidate = candidates.get(0);
        assertEquals("StreamCo", candidate.get("counterparty").asText());
        assertEquals("MONTHLY", candidate.get("cadence").asText());

        // adult cannot see candidates
        mvc.perform(get("/finance/bills/candidates").session(adultSession))
                .andExpect(status().isForbidden());

        MvcResult created = mvc.perform(post("/finance/bills").with(csrf()).session(adminSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"StreamCo","amount":25.00,"cadence":"MONTHLY",
                                 "nextDueDate":"%s"}
                                """.formatted(candidate.get("nextDueDate").asText())))
                .andExpect(status().isCreated())
                .andReturn();
        long billId = json.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        // visible to an adult, with a derived state
        JsonNode bills = getJson("/finance/bills", adultSession);
        JsonNode tracked = null;
        for (JsonNode bill : bills) {
            if (bill.get("id").asLong() == billId) {
                tracked = bill;
            }
        }
        assertTrue(tracked != null);
        assertTrue(Set.of("UPCOMING", "DUE").contains(tracked.get("state").asText()));

        // archived bills disappear
        mvc.perform(delete("/finance/bills/" + billId).with(csrf()).session(adminSession))
                .andExpect(status().isNoContent());
        assertFalse(getJson("/finance/bills", adminSession).toString().contains("\"id\":" + billId));
    }

    @Test
    void overdueBillBecomesPaidWhenMatchingTransactionExists() throws Exception {
        LocalDate due = LocalDate.now().minusDays(10);
        MvcResult created = mvc.perform(post("/finance/bills").with(csrf()).session(adminSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Rent","amount":800.00,"cadence":"MONTHLY",
                                 "nextDueDate":"%s"}
                                """.formatted(due)))
                .andExpect(status().isCreated())
                .andReturn();
        long billId = json.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        JsonNode overdue = findBill(billId);
        assertEquals("OVERDUE", overdue.get("state").asText());
        assertFalse(overdue.get("paid").asBoolean());

        // the matching payment arrives
        addTransaction(sharedAccountId, due, "800.00", "Rent", null);

        JsonNode paid = findBill(billId);
        assertTrue(paid.get("paid").asBoolean());
        assertEquals("MONTHLY", paid.get("cadence").asText());
        assertFalse(paid.get("nextDueDate").asText().equals(due.toString()), "due date advances");
    }

    private JsonNode findBill(long billId) throws Exception {
        for (JsonNode bill : getJson("/finance/bills", adminSession)) {
            if (bill.get("id").asLong() == billId) {
                return bill;
            }
        }
        throw new IllegalStateException("bill not found: " + billId);
    }

    private void addCredit(long accountId, LocalDate day, String amount, String counterparty) {
        transactionRepository.saveAndFlush(Transaction.builder()
                .accountId(accountId)
                .txDate(day)
                .amount(new BigDecimal(amount))
                .direction("CREDIT")
                .status("imported")
                .description(counterparty)
                .counterparty(counterparty)
                .build());
    }

    @Test
    void goalProgressIsDerivedFromTransactions() throws Exception {
        // a dedicated account so other tests' transactions cannot leak in
        MvcResult account = mvc.perform(post("/finance/accounts").with(csrf()).session(adminSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Vacation Fund","iban":"AT611904300234573201","type":"SAVINGS",
                                 "currency":"EUR","ownerMemberId":%d}
                                """.formatted(adminId)))
                .andExpect(status().isCreated())
                .andReturn();
        long accountId = json.readTree(account.getResponse().getContentAsString()).get("id").asLong();

        mvc.perform(post("/finance/goals").with(csrf()).session(adminSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Vacation\",\"targetAmount\":100,\"accountId\":%d}"
                                .formatted(accountId)))
                .andExpect(status().isCreated());

        addCredit(accountId, LocalDate.now(), "60.00", "Transfer in");
        addTransaction(accountId, LocalDate.now(), "10.00", "Withdrawal", null);

        JsonNode goal = getJson("/finance/goals", adminSession).get(0);
        assertEquals(0, goal.get("progress").decimalValue().compareTo(new BigDecimal("50.00")),
                "progress = credits - debits since start");
        assertFalse(goal.get("achieved").asBoolean());

        addCredit(accountId, LocalDate.now(), "50.00", "Transfer in");
        assertTrue(getJson("/finance/goals", adminSession).get(0).get("achieved").asBoolean(),
                "reaching the target is derived, not stored");

        // adults cannot create goals, children cannot see them
        mvc.perform(post("/finance/goals").with(csrf()).session(adultSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Sneaky\",\"targetAmount\":10,\"accountId\":%d}"
                                .formatted(adultAccountId)))
                .andExpect(status().isForbidden());
        mvc.perform(get("/finance/goals").session(childSession))
                .andExpect(status().isForbidden());
    }

    @Test
    void debtScheduleFeedsNetWorth() throws Exception {
        LocalDate started = LocalDate.now().minusMonths(5);
        MvcResult debt = mvc.perform(post("/finance/debts").with(csrf()).session(adminSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Car Loan","principal":1000,"annualInterestRate":0,
                                 "monthlyPayment":100,"startedOn":"%s"}
                                """.formatted(started)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode debtNode = json.readTree(debt.getResponse().getContentAsString());
        assertEquals(0, debtNode.get("remaining").decimalValue().compareTo(new BigDecimal("500")));
        assertEquals(5, debtNode.get("monthsLeft").asInt());
        assertFalse(debtNode.get("paid").asBoolean());

        // one account with a real balance; every other account is at zero
        var shared = accountRepository.findById(sharedAccountId).orElseThrow();
        shared.setBalance(new BigDecimal("250.00"));
        accountRepository.saveAndFlush(shared);

        JsonNode worth = getJson("/finance/net-worth", adminSession);
        assertEquals(0, worth.get("assets").decimalValue().compareTo(new BigDecimal("250.00")));
        assertEquals(0, worth.get("liabilities").decimalValue().compareTo(new BigDecimal("500")));
        assertEquals(0, worth.get("netWorth").decimalValue().compareTo(new BigDecimal("-250.00")));

        // non-admin mutations are rejected
        mvc.perform(post("/finance/debts").with(csrf()).session(adultSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Fake","principal":10,"annualInterestRate":0,
                                 "monthlyPayment":1,"startedOn":"%s"}
                                """.formatted(started)))
                .andExpect(status().isForbidden());
    }
}
