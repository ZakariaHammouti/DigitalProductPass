package org.dpp.backend.productmodel;

import java.time.Instant;

public record ProductModelOverviewDto(
        String id,
        String name,
        String productType,
        Instant updatedAt,
        boolean locked,
        boolean hasPassports
) {
}
