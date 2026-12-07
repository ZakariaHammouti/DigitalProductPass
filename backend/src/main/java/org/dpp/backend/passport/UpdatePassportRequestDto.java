package org.dpp.backend.passport;

import java.util.Map;

public record UpdatePassportRequestDto(
        Map<String, Object> data
) {
}
