package org.dpp.backend.passport;

import jakarta.validation.constraints.NotBlank;

public record CreatePassportRequestDto(
        @NotBlank(message = "Modell darf nicht leer sein")
        String modelId,
        @NotBlank(message = "Seriennummer darf nicht leer sein")
        String serialNumber
) {
}
