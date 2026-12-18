package de.ityreh.vilicus.identity.internal.web.dto;

import de.ityreh.vilicus.identity.api.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record InviteRequest(
        @NotBlank @Email String email,
        @NotNull Role role) {
}
