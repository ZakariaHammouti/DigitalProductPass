package org.dpp.backend.aisuggestions;

import lombok.Builder;
import org.bson.types.Binary;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

@Builder(toBuilder = true)
@Document("uploads")
public record DatasheetUpload(
        @Id
        String id,
        String manufacturerId,
        String modelId,
        String fileName,
        Binary content,
        Map<String, Object> suggestions,
        Instant createdAt
) {
}
