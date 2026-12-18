package de.ityreh.vilicus.identity;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.ityreh.vilicus.finance.repository.UserRepository;
import de.ityreh.vilicus.identity.internal.repository.AuditLogRepository;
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

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The identity lifecycle against a real PostgreSQL with real Liquibase
 * migrations, real Spring Session and the real security configuration:
 * setup, login, invite, accept, member administration, lockout, reset.
 */
@SpringBootTest(properties = {
        "spring.liquibase.enabled=true",
        "spring.jpa.hibernate.ddl-auto=none"
})
@AutoConfigureMockMvc
@Testcontainers
class IdentityApiIntegrationTest {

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
    @Autowired
    private UserRepository financeUsers;
    @Autowired
    private AuditLogRepository auditLogs;

    @Test
    void fullIdentityLifecycle() throws Exception {
        // --- CSRF is enforced
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@example.org\",\"password\":\"Secret123!\"}"))
                .andExpect(status().isForbidden());

        // --- first-run setup
        mvc.perform(get("/setup/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.needsSetup").value(true));

        MvcResult setup = mvc.perform(post("/setup").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"householdName":"Test Home","displayName":"Admin",
                                 "email":"admin@example.org","password":"Secret123!"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.modules.FINANCE").value(true))
                .andReturn();
        MockHttpSession adminSession = (MockHttpSession) setup.getRequest().getSession(false);

        // second setup is rejected
        mvc.perform(post("/setup").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"householdName":"Other","displayName":"Other",
                                 "email":"other@example.org","password":"Secret123!"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("SETUP_ALREADY_COMPLETED"));

        // --- the session identifies the admin; finance got its user projection
        mvc.perform(get("/auth/me").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("admin@example.org"));
        // the legacy finance module still serves its endpoints under session auth
        mvc.perform(get("/accounts").session(adminSession))
                .andExpect(status().isOk());
        assertTrue(financeUsers.findByEmail("admin@example.org").isPresent(),
                "finance should have projected the member via MemberActivated");

        // --- admin invites a child
        MvcResult invite = mvc.perform(post("/invites").with(csrf()).session(adminSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"kid@example.org\",\"role\":\"CHILD\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String inviteToken = json.readTree(invite.getResponse().getContentAsString()).get("token").asText();

        mvc.perform(get("/invites/" + inviteToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("kid@example.org"))
                .andExpect(jsonPath("$.role").value("CHILD"));

        // --- the child accepts it and is logged in
        MvcResult accept = mvc.perform(post("/invites/" + inviteToken + "/accept").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"displayName\":\"Kid\",\"password\":\"Kidpass123\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("CHILD"))
                .andReturn();
        MockHttpSession childSession = (MockHttpSession) accept.getRequest().getSession(false);

        // one-time: the same link is gone
        mvc.perform(get("/invites/" + inviteToken))
                .andExpect(status().isGone())
                .andExpect(jsonPath("$.code").value("INVITE_INVALID"));

        // --- authorization: a child cannot administer members, an admin can
        mvc.perform(get("/members")).andExpect(status().isUnauthorized());
        mvc.perform(get("/members").session(childSession))
                .andExpect(status().isForbidden());
        MvcResult members = mvc.perform(get("/members").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andReturn();
        JsonNode memberList = json.readTree(members.getResponse().getContentAsString());
        long childId = -1;
        for (JsonNode member : memberList) {
            if (member.get("email").asText().equals("kid@example.org")) {
                childId = member.get("id").asLong();
            }
        }
        assertTrue(childId > 0);

        // --- toggling a module off for the child is visible in the member list
        mvc.perform(patch("/members/" + childId).with(csrf()).session(adminSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"modules\":{\"FINANCE\":false}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modules.FINANCE").value(false));

        // --- lockout: five failures lock the child login
        for (int attempt = 1; attempt <= 5; attempt++) {
            mvc.perform(post("/auth/login").with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"email\":\"kid@example.org\",\"password\":\"wrong-password\"}"))
                    .andExpect(status().isUnauthorized());
        }
        mvc.perform(post("/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"kid@example.org\",\"password\":\"Kidpass123\"}"))
                .andExpect(status().isLocked())
                .andExpect(jsonPath("$.code").value("AUTH_ACCOUNT_LOCKED"));

        // --- admin-issued reset clears the lockout and sets a new password
        MvcResult reset = mvc.perform(post("/members/" + childId + "/reset-password").with(csrf())
                        .session(adminSession))
                .andExpect(status().isOk())
                .andReturn();
        String resetToken = json.readTree(reset.getResponse().getContentAsString()).get("token").asText();

        mvc.perform(post("/auth/password-reset/" + resetToken).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"password\":\"Newpass456\"}"))
                .andExpect(status().isNoContent());

        mvc.perform(post("/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"kid@example.org\",\"password\":\"Newpass456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("kid@example.org"));

        // --- the audit trail recorded the mutations
        assertTrue(auditLogs.count() >= 5, "expected setup, invite, member and reset audit rows");

        // --- logout ends the admin session
        mvc.perform(post("/auth/logout").with(csrf()).session(adminSession))
                .andExpect(status().isNoContent());
    }
}
