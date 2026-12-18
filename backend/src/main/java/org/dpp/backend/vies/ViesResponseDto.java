package org.dpp.backend.vies;

public record ViesResponseDto(
        boolean isValid,
        String userError
) {
}
