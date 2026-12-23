package org.dpp.backend.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.dpp.backend.user.Role;
import org.dpp.backend.validation.MaxBytes;

public record RegisterRequestDto(
        @NotBlank(message = "Benutzername darf nicht leer sein")
        String username,

        @Email
        @NotBlank(message = "E-Mail darf nicht leer sein")
        String email,

        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$",
                message = "Passwort braucht mindestens 8 Zeichen, " +
                        "einen Groß- und einen Kleinbuchstaben," +
                        " eine Ziffer und " +
                        "ein Sonderzeichen")
        @MaxBytes(value = 72, message = "Passwort ist zu lang")
        @NotBlank(message = "Passwort darf nicht leer sein")
        String password,
        @NotBlank(message = "Firma darf nicht leer sein")
        String company,
        @NotNull(message = "Rolle darf nicht leer sein")
        Role role,
        @NotBlank(message = "USt-IdNr. darf nicht leer sein")
        @Pattern(
                regexp = "^(AT|BE|BG|CY|CZ|DE|DK|EE|EL|ES|FI|FR|HR|HU|IE|IT|LT|LU|LV|MT|NL|PL|PT|RO|SE|SI|SK)[0-9A-Z]{2,12}$",
                message = "USt-IdNr. muss mit einem EU-Ländercode beginnen (z. B. DE123456789)")
        String vatId,
        @NotBlank(message = "Handelsregisternummer darf nicht leer sein")
        String commercialRegisterNumber,
        @NotBlank(message = "Registergericht darf nicht leer sein")
        String registerCourt,
        String earNumber
) {
}

