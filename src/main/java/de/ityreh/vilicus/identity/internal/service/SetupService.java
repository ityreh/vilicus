package de.ityreh.vilicus.identity.internal.service;

import de.ityreh.vilicus.identity.api.MemberActivated;
import de.ityreh.vilicus.identity.api.Role;
import de.ityreh.vilicus.identity.internal.domain.AuditAction;
import de.ityreh.vilicus.identity.internal.domain.Household;
import de.ityreh.vilicus.identity.internal.domain.Member;
import de.ityreh.vilicus.identity.internal.exception.SetupAlreadyCompletedException;
import de.ityreh.vilicus.identity.internal.repository.HouseholdRepository;
import de.ityreh.vilicus.identity.internal.repository.MemberRepository;
import de.ityreh.vilicus.identity.internal.web.dto.SetupRequest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/**
 * First-run setup: create the household and its admin exactly once. The
 * singleton unique constraint on the household is the real guard - the count
 * check only produces a friendly error.
 */
@Service
public class SetupService {

    private final HouseholdRepository households;
    private final MemberRepository members;
    private final PasswordEncoder passwordEncoder;
    private final AuditService audit;
    private final ApplicationEventPublisher events;

    public SetupService(HouseholdRepository households, MemberRepository members,
                        PasswordEncoder passwordEncoder, AuditService audit,
                        ApplicationEventPublisher events) {
        this.households = households;
        this.members = members;
        this.passwordEncoder = passwordEncoder;
        this.audit = audit;
        this.events = events;
    }

    public boolean needsSetup() {
        return households.count() == 0;
    }

    @Transactional
    public Member setup(SetupRequest request) {
        if (households.count() > 0) {
            throw new SetupAlreadyCompletedException();
        }
        Household household;
        try {
            household = households.saveAndFlush(Household.builder().name(request.householdName()).build());
        } catch (DataIntegrityViolationException ex) {
            throw new SetupAlreadyCompletedException();
        }
        Member admin = members.saveAndFlush(Member.builder()
                .householdId(household.getId())
                .email(request.email().toLowerCase(Locale.ROOT))
                .passwordHash(passwordEncoder.encode(request.password()))
                .displayName(request.displayName())
                .role(Role.ADMIN)
                .build());
        audit.record(null, AuditAction.SETUP_COMPLETED, "HOUSEHOLD", household.getId(), admin.getEmail());
        events.publishEvent(new MemberActivated(admin.getId(), admin.getEmail()));
        return admin;
    }
}
