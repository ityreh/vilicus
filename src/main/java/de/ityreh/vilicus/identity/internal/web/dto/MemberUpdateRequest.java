package de.ityreh.vilicus.identity.internal.web.dto;

import de.ityreh.vilicus.identity.api.ModuleKey;
import de.ityreh.vilicus.identity.api.Role;

import java.util.Map;

/** PATCH semantics: null fields are left unchanged. */
public record MemberUpdateRequest(
        Role role,
        Boolean enabled,
        Map<ModuleKey, Boolean> modules) {
}
