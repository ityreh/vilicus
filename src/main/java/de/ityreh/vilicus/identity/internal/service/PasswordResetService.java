package de.ityreh.vilicus.identity.internal.service;

import de.ityreh.vilicus.identity.api.AccessControl;
import de.ityreh.vilicus.identity.internal.domain.AuditAction;
import de.ityreh.vilicus.identity.internal.domain.Member;
import de.ityreh.vilicus.identity.internal.domain.PasswordReset;
import de.ityreh.vilicus.identity.internal.exception.ResetTokenInvalidException;
import de.ityreh.vilicus.identity.internal.repository.MemberRepository;
import de.ityreh.vilicus.identity.internal.repository.PasswordResetRepository;
import de.ityreh.vilicus.identity.internal.support.TokenHasher;
import de.ityreh.vilicus.identity.internal.web.dto.PasswordResetRequest;
import de.ityreh.vilicus.identity.internal.web.dto.ResetPasswordResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

/**
 * Password reset without email: an admin issues a one-time link and hands it
 * to the member. Completing it also clears any lockout.
 */
@Service
public class PasswordResetService {

    static final Duration RESET_TTL = Duration.ofHours(24);

    private final PasswordResetRepository resets;
    private final MemberRepository members;
    private final PasswordEncoder passwordEncoder;
    private final AccessControl access;
    private final AuditService audit;

    public PasswordResetService(PasswordResetRepository resets, MemberRepository members,
                                PasswordEncoder passwordEncoder, AccessControl access, AuditService audit) {
        this.resets = resets;
        this.members = members;
        this.passwordEncoder = passwordEncoder;
        this.access = access;
        this.audit = audit;
    }

    @Transactional
    public ResetPasswordResponse issue(Long memberId) {
        access.requireAdmin();
        Member member = members.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found"));
        String token = TokenHasher.newToken();
        Instant expiresAt = Instant.now().plus(RESET_TTL);
        resets.save(PasswordReset.builder()
                .memberId(memberId)
                .tokenHash(TokenHasher.hash(token))
                .expiresAt(expiresAt)
                .build());
        audit.record(access.currentMember().value(), AuditAction.PASSWORD_RESET_ISSUED, "MEMBER", memberId,
                member.getEmail());
        return new ResetPasswordResponse(token, expiresAt);
    }

    @Transactional
    public void complete(String token, PasswordResetRequest request) {
        PasswordReset reset = resets.findByTokenHash(TokenHasher.hash(token))
                .orElseThrow(ResetTokenInvalidException::new);
        if (reset.getUsedAt() != null || reset.getExpiresAt().isBefore(Instant.now())) {
            throw new ResetTokenInvalidException();
        }
        Member member = members.findById(reset.getMemberId())
                .orElseThrow(ResetTokenInvalidException::new);
        member.setPasswordHash(passwordEncoder.encode(request.password()));
        member.setFailedLoginAttempts(0);
        member.setLockedUntil(null);
        members.save(member);

        reset.setUsedAt(Instant.now());
        resets.save(reset);
        audit.record(null, AuditAction.PASSWORD_RESET_COMPLETED, "MEMBER", member.getId(), member.getEmail());
    }
}
