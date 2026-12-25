package org.dpp.backend.passport;

import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Builder(toBuilder = true)
@CompoundIndex(name = "model_serial_unique", def = "{'modelId': 1, 'serialNumber': 1}", unique = true)
@Document("passport")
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
        Instant updatedAt,
        String predecessorId,
        String newUsage
) {
}
