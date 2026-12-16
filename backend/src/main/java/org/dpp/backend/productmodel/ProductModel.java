package org.dpp.backend.productmodel;

import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

@Builder(toBuilder = true)
@CompoundIndex(name = "manufacturer_name_unique", def =
        "{'manufacturerId': 1, 'name': 1}", unique = true)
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
