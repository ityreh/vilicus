package de.ityreh.vilicus.identity.internal.service;

import de.ityreh.vilicus.identity.internal.domain.Member;
import de.ityreh.vilicus.identity.internal.exception.AccountLockedException;
import de.ityreh.vilicus.identity.internal.repository.MemberRepository;
import de.ityreh.vilicus.identity.internal.web.dto.LoginRequest;
import de.ityreh.vilicus.identity.internal.web.dto.MemberDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;

/**
 * Password login with lockout: five failures lock the member for fifteen
 * minutes. The authenticated security context is stored in the HTTP session
 * (Spring Session JDBC), not in a token.
 */
@Service
public class AuthService {

    static final int MAX_FAILED_ATTEMPTS = 5;
    static final Duration LOCK_DURATION = Duration.ofMinutes(15);

    private final MemberRepository members;
    private final AuthenticationManager authenticationManager;
    private final MemberService memberService;

    public AuthService(MemberRepository members, AuthenticationManager authenticationManager,
                       MemberService memberService) {
        this.members = members;
        this.authenticationManager = authenticationManager;
        this.memberService = memberService;
    }

    public MemberDto login(LoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        Member member = members.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        if (member.getLockedUntil() != null && member.getLockedUntil().isAfter(Instant.now())) {
            throw new AccountLockedException(member.getLockedUntil());
        }
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email().toLowerCase(Locale.ROOT), request.password()));
            member.setFailedLoginAttempts(0);
            member.setLockedUntil(null);
            members.save(member);

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            new HttpSessionSecurityContextRepository().saveContext(context, httpRequest, httpResponse);

            return memberService.toDto(member);
        } catch (BadCredentialsException ex) {
            int attempts = member.getFailedLoginAttempts() + 1;
            member.setFailedLoginAttempts(attempts);
            if (attempts >= MAX_FAILED_ATTEMPTS) {
                member.setLockedUntil(Instant.now().plus(LOCK_DURATION));
            }
            members.save(member);
            throw ex;
        }
    }
}
