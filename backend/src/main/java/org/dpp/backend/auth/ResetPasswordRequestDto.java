package org.dpp.backend.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.dpp.backend.validation.MaxBytes;

public record ResetPasswordRequestDto(
        @NotBlank(message = "E-Mail darf nicht leer sein")
        String email,
        @NotBlank(message = "Code darf nicht leer sein")
        String code,
        @NotBlank(message = "Neues Passwort darf nicht leer sein")
        @MaxBytes(value = 72, message = "Passwort ist zu lang")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$",
                message = "Passwort braucht mindestens 8 Zeichen, " +
                        "einen Groß- und einen Kleinbuchstaben," +
                        " eine Ziffer und " +
                        "ein Sonderzeichen")
        String newPassword) {
}
