package org.dpp.backend.passport;

import jakarta.validation.Valid;
import lombok.Builder;
import org.springframework.data.annotation.Id;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Builder(toBuilder = true)
public record Passport(
        @Id
        String id,
        String modelId,
        String manufacturerId,
        String serialNumber,
        PassportStatus status,
        boolean published,
        Map<String, Object> data,
        List<HistoryEvent> history,
        Instant createdAt,
        Instant updatedAt

) {
}
