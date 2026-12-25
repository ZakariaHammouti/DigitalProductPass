package org.dpp.backend.productmodel;

import org.bson.types.Binary;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("modelImages")
public record ModelImage(
        @Id
        String modelId,
        Binary content,
        String contentType
) {
}
