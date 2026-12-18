package de.ityreh.vilicus.identity.internal.domain;

import de.ityreh.vilicus.identity.api.ModuleKey;
import de.ityreh.vilicus.identity.api.Role;

/** Default module access per role, before per-member overrides apply. */
public final class RolePresets {

    private RolePresets() {
    }

    public static boolean defaultAccess(Role role, ModuleKey module) {
        return switch (role) {
            case ADMIN, ADULT -> true;
            case CHILD -> module == ModuleKey.FINANCE;
        };
    }
}
