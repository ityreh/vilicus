package de.ityreh.vilicus.identity.internal.service;

import de.ityreh.vilicus.identity.api.AccessControl;
import de.ityreh.vilicus.identity.api.MemberActivated;
import de.ityreh.vilicus.identity.internal.domain.AuditAction;
import de.ityreh.vilicus.identity.internal.domain.Invite;
import de.ityreh.vilicus.identity.internal.domain.Member;
import de.ityreh.vilicus.identity.internal.exception.InviteInvalidException;
import de.ityreh.vilicus.identity.internal.repository.HouseholdRepository;
import de.ityreh.vilicus.identity.internal.repository.InviteRepository;
import de.ityreh.vilicus.identity.internal.repository.MemberRepository;
import de.ityreh.vilicus.identity.internal.support.TokenHasher;
import de.ityreh.vilicus.identity.internal.web.dto.InviteAcceptRequest;
import de.ityreh.vilicus.identity.internal.web.dto.InviteCreatedResponse;
import de.ityreh.vilicus.identity.internal.web.dto.InviteInfoResponse;
import de.ityreh.vilicus.identity.internal.web.dto.InviteRequest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;

/**
 * Invites: an admin mints a one-time link, the invited person accepts it and
 * becomes a member. Only the SHA-256 hash of the token is stored.
 */
@Service
public class InviteService {

    static final Duration INVITE_TTL = Duration.ofDays(7);

    private final InviteRepository invites;
    private final MemberRepository members;
    private final HouseholdRepository households;
    private final PasswordEncoder passwordEncoder;
    private final AccessControl access;
    private final AuditService audit;
    private final ApplicationEventPublisher events;

    public InviteService(InviteRepository invites, MemberRepository members, HouseholdRepository households,
                         PasswordEncoder passwordEncoder, AccessControl access, AuditService audit,
                         ApplicationEventPublisher events) {
        this.invites = invites;
        this.members = members;
        this.households = households;
        this.passwordEncoder = passwordEncoder;
        this.access = access;
        this.audit = audit;
        this.events = events;
    }

    @Transactional
    public InviteCreatedResponse create(InviteRequest request) {
        access.requireAdmin();
        String email = request.email().toLowerCase(Locale.ROOT);
        if (members.findByEmailIgnoreCase(email).isPresent()) {
            throw new IllegalArgumentException("A member with this email already exists");
        }
        String token = TokenHasher.newToken();
        Instant expiresAt = Instant.now().plus(INVITE_TTL);
        Invite invite = invites.save(Invite.builder()
                .householdId(households.findFirstByOrderByIdAsc()
                        .orElseThrow(() -> new IllegalStateException("No household exists"))
                        .getId())
                .email(email)
                .role(request.role())
                .tokenHash(TokenHasher.hash(token))
                .expiresAt(expiresAt)
                .createdBy(access.currentMember().value())
                .build());
        audit.record(access.currentMember().value(), AuditAction.INVITE_CREATED, "INVITE", invite.getId(), email);
        return new InviteCreatedResponse(token, expiresAt);
    }

    public InviteInfoResponse info(String token) {
        Invite invite = validInvite(token);
        return new InviteInfoResponse(invite.getEmail(), invite.getRole(), invite.getExpiresAt());
    }

    @Transactional
    public Member accept(String token, InviteAcceptRequest request) {
        Invite invite = validInvite(token);
        if (members.findByEmailIgnoreCase(invite.getEmail()).isPresent()) {
            throw new IllegalArgumentException("A member with this email already exists");
        }
        Member member = members.saveAndFlush(Member.builder()
                .householdId(invite.getHouseholdId())
                .email(invite.getEmail())
                .passwordHash(passwordEncoder.encode(request.password()))
                .displayName(request.displayName())
                .role(invite.getRole())
                .build());
        invite.setAcceptedAt(Instant.now());
        invites.save(invite);
        audit.record(null, AuditAction.INVITE_ACCEPTED, "MEMBER", member.getId(), invite.getEmail());
        events.publishEvent(new MemberActivated(member.getId(), member.getEmail()));
        return member;
    }

    private Invite validInvite(String token) {
        Invite invite = invites.findByTokenHash(TokenHasher.hash(token))
                .orElseThrow(InviteInvalidException::new);
        if (invite.getAcceptedAt() != null || invite.getExpiresAt().isBefore(Instant.now())) {
            throw new InviteInvalidException();
        }
        return invite;
    }
}
