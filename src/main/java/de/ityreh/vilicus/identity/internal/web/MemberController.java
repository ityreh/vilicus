package de.ityreh.vilicus.identity.internal.web;

import de.ityreh.vilicus.identity.internal.service.MemberService;
import de.ityreh.vilicus.identity.internal.service.PasswordResetService;
import de.ityreh.vilicus.identity.internal.web.dto.MemberDto;
import de.ityreh.vilicus.identity.internal.web.dto.MemberUpdateRequest;
import de.ityreh.vilicus.identity.internal.web.dto.ResetPasswordResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/members")
public class MemberController {

    private final MemberService memberService;
    private final PasswordResetService passwordResetService;

    public MemberController(MemberService memberService, PasswordResetService passwordResetService) {
        this.memberService = memberService;
        this.passwordResetService = passwordResetService;
    }

    @GetMapping
    public List<MemberDto> list() {
        return memberService.list();
    }

    @PatchMapping("/{id}")
    public MemberDto update(@PathVariable Long id, @RequestBody MemberUpdateRequest request) {
        return memberService.update(id, request);
    }

    @PostMapping("/{id}/reset-password")
    public ResetPasswordResponse resetPassword(@PathVariable Long id) {
        return passwordResetService.issue(id);
    }
}
