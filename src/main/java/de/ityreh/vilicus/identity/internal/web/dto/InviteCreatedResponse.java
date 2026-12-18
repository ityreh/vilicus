package de.ityreh.vilicus.identity.internal.web.dto;

import java.time.Instant;

/** The raw token is only ever returned once, to be shared out of band. */
public record InviteCreatedResponse(String token, Instant expiresAt) {
}
