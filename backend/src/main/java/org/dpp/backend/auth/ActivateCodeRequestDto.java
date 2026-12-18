package org.dpp.backend.auth;

import jakarta.validation.constraints.NotBlank;

public record ActivateCodeRequestDto(
        @NotBlank(message = "Benutzername darf nicht leer sein")
        String username,
        @NotBlank(message = "Passwort darf nicht leer sein")
        String password,
        @NotBlank(message = "Aktivierungscode darf nicht leer sein")
        String activationCode
) {
}
