package de.ityreh.vilicus.identity.internal.web;

import de.ityreh.vilicus.identity.internal.domain.Member;
import de.ityreh.vilicus.identity.internal.service.AuthService;
import de.ityreh.vilicus.identity.internal.service.InviteService;
import de.ityreh.vilicus.identity.internal.web.dto.InviteAcceptRequest;
import de.ityreh.vilicus.identity.internal.web.dto.InviteCreatedResponse;
import de.ityreh.vilicus.identity.internal.web.dto.InviteInfoResponse;
import de.ityreh.vilicus.identity.internal.web.dto.InviteRequest;
import de.ityreh.vilicus.identity.internal.web.dto.LoginRequest;
import de.ityreh.vilicus.identity.internal.web.dto.MemberDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/invites")
public class InviteController {

    private final InviteService inviteService;
    private final AuthService authService;

    public InviteController(InviteService inviteService, AuthService authService) {
        this.inviteService = inviteService;
        this.authService = authService;
    }

    /** Admin only - enforced by the service. */
    @PostMapping
    public ResponseEntity<InviteCreatedResponse> create(@Valid @RequestBody InviteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inviteService.create(request));
    }

    @GetMapping("/{token}")
    public InviteInfoResponse info(@PathVariable String token) {
        return inviteService.info(token);
    }

    /** Creates the member from the invite and logs them in. */
    @PostMapping("/{token}/accept")
    public ResponseEntity<MemberDto> accept(@PathVariable String token,
                                            @Valid @RequestBody InviteAcceptRequest request,
                                            HttpServletRequest httpRequest,
                                            HttpServletResponse httpResponse) {
        Member member = inviteService.accept(token, request);
        MemberDto dto = authService.login(new LoginRequest(member.getEmail(), request.password()),
                httpRequest, httpResponse);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }
}
