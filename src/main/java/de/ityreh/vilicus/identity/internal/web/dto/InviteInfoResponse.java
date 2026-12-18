package de.ityreh.vilicus.identity.internal.web.dto;

import de.ityreh.vilicus.identity.api.Role;

import java.time.Instant;

public record InviteInfoResponse(String email, Role role, Instant expiresAt) {
}
