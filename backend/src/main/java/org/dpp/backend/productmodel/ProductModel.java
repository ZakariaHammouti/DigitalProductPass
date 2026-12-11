package org.dpp.backend.productmodel;

import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

@Builder(toBuilder = true)
@Document("productModels") //sonst nimmt spring ProductModel also klassenname kleingeschrieben
public record ProductModel(
        @Id
        String id,
        String manufacturerId,
        String productType,
        String name,
        Map<String, Object> data,
        Instant createdAt,
        Instant updatedAt,
        boolean locked
) {
}
