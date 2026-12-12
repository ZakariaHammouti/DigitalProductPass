package org.dpp.backend.passport;

import java.time.Instant;

public record PassportOverviewDto(
        String id,
        String serialNumber,
        PassportState state,
        Instant updatedAt
) {
}
