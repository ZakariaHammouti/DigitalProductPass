package org.dpp.backend.auth;

import jakarta.validation.constraints.NotBlank;

public record ForgotPasswordRequestDto(
        @NotBlank(message = "E-Mail darf nicht leer sein")
        String email
) {
}
