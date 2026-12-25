package org.dpp.backend.passport;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Map;

public record CreateFollowUpPassportRequestDto(
        @NotBlank(message = "Neue Verwendung darf nicht leer sein")
        String newUsage,
        @NotBlank(message = "Seriennummer darf nicht leer sein")
        @Size(max = 24, message = "Seriennummer darf höchstens 24 Zeichen lang sein")
        String serialNumber,
        @NotNull(message = "Daten dürfen nicht fehlen")
        Map<String, Object> data
) {
}
