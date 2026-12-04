package org.dpp.backend.productmodel;

import jakarta.validation.constraints.NotBlank;

import java.util.Map;

public record UpdateProductModelRequestDto(
        @NotBlank(message = "Modellname darf nicht leer sein")
        String name,
        Map<String, Object> data
) {
}
