package de.ityreh.vilicus.identity.internal.web;

import de.ityreh.vilicus.identity.internal.service.AuthService;
import de.ityreh.vilicus.identity.internal.service.MemberService;
import de.ityreh.vilicus.identity.internal.service.PasswordResetService;
import de.ityreh.vilicus.identity.internal.web.dto.LoginRequest;
import de.ityreh.vilicus.identity.internal.web.dto.MemberDto;
import de.ityreh.vilicus.identity.internal.web.dto.PasswordResetRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final MemberService memberService;
    private final PasswordResetService passwordResetService;

    public AuthController(AuthService authService, MemberService memberService,
                          PasswordResetService passwordResetService) {
        this.authService = authService;
        this.memberService = memberService;
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/login")
    public MemberDto login(@Valid @RequestBody LoginRequest request,
                           HttpServletRequest httpRequest,
                           HttpServletResponse httpResponse) {
        return authService.login(request, httpRequest, httpResponse);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public MemberDto me(Authentication authentication) {
        return memberService.byEmail(authentication.getName());
    }

    @PostMapping("/password-reset/{token}")
    public ResponseEntity<Void> completePasswordReset(@PathVariable String token,
                                                      @Valid @RequestBody PasswordResetRequest request) {
        passwordResetService.complete(token, request);
        return ResponseEntity.noContent().build();
    }
}
