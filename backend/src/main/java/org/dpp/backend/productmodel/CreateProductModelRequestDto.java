package org.dpp.backend.productmodel;

import jakarta.validation.constraints.NotBlank;

import java.util.Map;

public record CreateProductModelRequestDto(
        @NotBlank(message = "Modellname darf nicht leer sein")
        String name,
        @NotBlank(message = "Produkttyp darf nicht leer sein")
        String productType,
        Map<String, Object> data,
        String uploadId
) {
}
