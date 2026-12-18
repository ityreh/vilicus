package de.ityreh.vilicus.identity.internal.web.dto;

import de.ityreh.vilicus.identity.api.ModuleKey;
import de.ityreh.vilicus.identity.api.Role;

import java.util.Map;

public record MemberDto(
        Long id,
        String email,
        String displayName,
        Role role,
        boolean enabled,
        Map<ModuleKey, Boolean> modules) {
}
