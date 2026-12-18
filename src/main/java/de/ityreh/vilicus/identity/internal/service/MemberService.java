package de.ityreh.vilicus.identity.internal.service;

import de.ityreh.vilicus.identity.api.AccessControl;
import de.ityreh.vilicus.identity.api.ModuleKey;
import de.ityreh.vilicus.identity.api.Role;
import de.ityreh.vilicus.identity.internal.domain.AuditAction;
import de.ityreh.vilicus.identity.internal.domain.Member;
import de.ityreh.vilicus.identity.internal.domain.ModulePermission;
import de.ityreh.vilicus.identity.internal.repository.MemberRepository;
import de.ityreh.vilicus.identity.internal.repository.ModulePermissionRepository;
import de.ityreh.vilicus.identity.internal.web.dto.MemberDto;
import de.ityreh.vilicus.identity.internal.web.dto.MemberUpdateRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/** Member administration: listing and changing role, enabled state and toggles. */
@Service
public class MemberService {

    private final MemberRepository members;
    private final ModulePermissionRepository modulePermissions;
    private final ModuleAccessResolver moduleAccess;
    private final AccessControl access;
    private final AuditService audit;

    public MemberService(MemberRepository members, ModulePermissionRepository modulePermissions,
                         ModuleAccessResolver moduleAccess, AccessControl access, AuditService audit) {
        this.members = members;
        this.modulePermissions = modulePermissions;
        this.moduleAccess = moduleAccess;
        this.access = access;
        this.audit = audit;
    }

    public List<MemberDto> list() {
        access.requireAdmin();
        return members.findAllByOrderByDisplayNameAsc().stream().map(this::toDto).toList();
    }

    /** Self view - /auth/me - no admin check. */
    public MemberDto byEmail(String email) {
        return members.findByEmailIgnoreCase(email)
                .map(this::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Member not found"));
    }

    @Transactional
    public MemberDto update(Long memberId, MemberUpdateRequest request) {
        access.requireAdmin();
        Member member = members.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found"));

        boolean isSelf = memberId.equals(access.currentMember().value());
        if (isSelf && (Boolean.FALSE.equals(request.enabled())
                || (request.role() != null && request.role() != Role.ADMIN))) {
            throw new IllegalArgumentException("You cannot demote or disable yourself");
        }

        if (request.role() != null) {
            member.setRole(request.role());
        }
        if (request.enabled() != null) {
            member.setEnabled(request.enabled());
        }
        members.save(member);

        Map<ModuleKey, Boolean> toggles = request.modules();
        if (toggles != null) {
            toggles.forEach((module, enabled) -> {
                ModulePermission permission = modulePermissions
                        .findByMemberIdAndModuleKey(memberId, module)
                        .orElseGet(() -> ModulePermission.builder().memberId(memberId).moduleKey(module).build());
                permission.setEnabled(enabled);
                modulePermissions.save(permission);
            });
        }

        audit.record(access.currentMember().value(), AuditAction.MEMBER_UPDATED, "MEMBER", memberId,
                "role=" + member.getRole() + ", enabled=" + member.isEnabled());
        return toDto(member);
    }

    public MemberDto toDto(Member member) {
        return new MemberDto(member.getId(), member.getEmail(), member.getDisplayName(),
                member.getRole(), member.isEnabled(),
                moduleAccess.effectiveModules(member.getId(), member.getRole()));
    }
}
