package org.dpp.backend.passport;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreatePassportRequestDto(
        @NotBlank(message = "Modell darf nicht leer sein")
        String modelId,
        @NotBlank(message = "Seriennummer darf nicht leer sein")
        @Size(max = 24, message = "Seriennummer darf höchstens 24 Zeichen lang sein")
        String serialNumber
) {
}
