package de.ityreh.vilicus.identity.internal.web.dto;

import java.time.Instant;

public record ResetPasswordResponse(String token, Instant expiresAt) {
}
