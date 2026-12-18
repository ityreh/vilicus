package de.ityreh.vilicus.identity.internal.repository;

import de.ityreh.vilicus.identity.api.ModuleKey;
import de.ityreh.vilicus.identity.api.Role;
import de.ityreh.vilicus.identity.internal.domain.AuditAction;
import de.ityreh.vilicus.identity.internal.domain.AuditLog;
import de.ityreh.vilicus.identity.internal.domain.Household;
import de.ityreh.vilicus.identity.internal.domain.Invite;
import de.ityreh.vilicus.identity.internal.domain.Member;
import de.ityreh.vilicus.identity.internal.domain.ModulePermission;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class IdentityRepositoryTest {

    @Autowired
    private HouseholdRepository households;
    @Autowired
    private MemberRepository members;
    @Autowired
    private ModulePermissionRepository modulePermissions;
    @Autowired
    private InviteRepository invites;
    @Autowired
    private AuditLogRepository auditLogs;

    private Household household() {
        return households.saveAndFlush(Household.builder().name("Test household").build());
    }

    private Member member(Household household, String email) {
        return members.saveAndFlush(Member.builder()
                .householdId(household.getId())
                .email(email)
                .passwordHash("hash")
                .displayName("Max")
                .role(Role.ADULT)
                .build());
    }

    @Test
    void onlyOneHouseholdCanExist() {
        household();
        assertEquals(1, households.count());
        assertThrows(DataIntegrityViolationException.class, this::household);
    }

    @Test
    void memberEmailIsUniqueAndFoundCaseInsensitively() {
        Household household = household();
        member(household, "max@example.org");

        assertTrue(members.findByEmailIgnoreCase("MAX@example.org").isPresent());
        assertThrows(DataIntegrityViolationException.class, () -> member(household, "max@example.org"));
    }

    @Test
    void modulePermissionIsUniquePerMemberAndModule() {
        Household household = household();
        Member member = member(household, "max@example.org");
        modulePermissions.saveAndFlush(ModulePermission.builder()
                .memberId(member.getId()).moduleKey(ModuleKey.FINANCE).enabled(true).build());

        assertTrue(modulePermissions.findByMemberIdAndModuleKey(member.getId(), ModuleKey.FINANCE)
                .orElseThrow().isEnabled());
        assertThrows(DataIntegrityViolationException.class, () -> modulePermissions.saveAndFlush(
                ModulePermission.builder()
                        .memberId(member.getId()).moduleKey(ModuleKey.FINANCE).enabled(false).build()));
    }

    @Test
    void inviteIsFoundByTokenHash() {
        Household household = household();
        invites.saveAndFlush(Invite.builder()
                .householdId(household.getId())
                .email("kid@example.org")
                .role(Role.CHILD)
                .tokenHash("abc123")
                .expiresAt(Instant.now().plusSeconds(3600))
                .build());

        assertTrue(invites.findByTokenHash("abc123").isPresent());
        assertTrue(invites.findByTokenHash("wrong").isEmpty());
    }

    @Test
    void auditLogAllowsAnonymousActor() {
        auditLogs.saveAndFlush(AuditLog.builder()
                .action(AuditAction.SETUP_COMPLETED)
                .targetType("HOUSEHOLD")
                .targetId(1L)
                .detail("first run")
                .build());

        assertEquals(1, auditLogs.count());
    }
}
