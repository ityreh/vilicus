package de.ityreh.vilicus.finance;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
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
}
