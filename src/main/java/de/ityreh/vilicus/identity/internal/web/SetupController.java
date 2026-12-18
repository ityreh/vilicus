package de.ityreh.vilicus.identity.internal.web;

import de.ityreh.vilicus.identity.internal.service.AuthService;
import de.ityreh.vilicus.identity.internal.service.SetupService;
import de.ityreh.vilicus.identity.internal.web.dto.LoginRequest;
import de.ityreh.vilicus.identity.internal.web.dto.MemberDto;
import de.ityreh.vilicus.identity.internal.web.dto.SetupRequest;
import de.ityreh.vilicus.identity.internal.web.dto.SetupStatusResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/setup")
public class SetupController {

    private final SetupService setupService;
    private final AuthService authService;

    public SetupController(SetupService setupService, AuthService authService) {
        this.setupService = setupService;
        this.authService = authService;
    }

    @GetMapping("/status")
    public SetupStatusResponse status() {
        return new SetupStatusResponse(setupService.needsSetup());
    }

    /** Creates the household and its admin, then logs the admin in. */
    @PostMapping
    public ResponseEntity<MemberDto> setup(@Valid @RequestBody SetupRequest request,
                                           HttpServletRequest httpRequest,
                                           HttpServletResponse httpResponse) {
        setupService.setup(request);
        MemberDto admin = authService.login(new LoginRequest(request.email(), request.password()),
                httpRequest, httpResponse);
        return ResponseEntity.status(HttpStatus.CREATED).body(admin);
    }
}
