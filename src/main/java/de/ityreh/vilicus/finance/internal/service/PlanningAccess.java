package de.ityreh.vilicus.finance.internal.service;

import de.ityreh.vilicus.identity.api.AccessControl;
import de.ityreh.vilicus.identity.api.ModuleKey;
import de.ityreh.vilicus.identity.api.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

/**
 * The one rule for household planning views (budgets, bills, goals, debts):
 * finance module access, and never for children.
 */
@Service
@RequiredArgsConstructor
public class PlanningAccess {

    private final AccessControl access;

    public void requireView() {
        access.requireModule(ModuleKey.FINANCE);
        if (access.currentRole() == Role.CHILD) {
            throw new AccessDeniedException("Children have no household planning view");
        }
    }
}
