package de.ityreh.vilicus.identity.internal.service;

import de.ityreh.vilicus.identity.api.AccessControl;
import de.ityreh.vilicus.identity.api.MemberId;
import de.ityreh.vilicus.identity.api.ModuleKey;
import de.ityreh.vilicus.identity.api.Role;
import de.ityreh.vilicus.identity.internal.security.MemberDetails;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/** Reads the current member from the security context and applies module rules. */
@Service
public class AccessControlImpl implements AccessControl {

    private final ModuleAccessResolver moduleAccess;

    public AccessControlImpl(ModuleAccessResolver moduleAccess) {
        this.moduleAccess = moduleAccess;
    }

    @Override
    public MemberId currentMember() {
        return new MemberId(currentDetails().getMemberId());
    }

    @Override
    public Role currentRole() {
        return currentDetails().getRole();
    }

    @Override
    public boolean canAccessModule(ModuleKey module) {
        MemberDetails details = currentDetails();
        return moduleAccess.canAccess(details.getMemberId(), details.getRole(), module);
    }

    @Override
    public void requireModule(ModuleKey module) {
        if (!canAccessModule(module)) {
            throw new AccessDeniedException("No access to module " + module);
        }
    }

    @Override
    public void requireAdmin() {
        if (currentDetails().getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Admin access required");
        }
    }

    private MemberDetails currentDetails() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof MemberDetails details)) {
            throw new AuthenticationCredentialsNotFoundException("No authenticated member");
        }
        return details;
    }
}
