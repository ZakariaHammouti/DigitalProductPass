package org.dpp.backend.aisuggestions;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;
import java.util.Optional;

public interface DatasheetUploadRepository extends MongoRepository<DatasheetUpload, String> {

    Optional<DatasheetUpload> findByIdAndManufacturerIdAndModelIdIsNull(String id, String manufacturerId);

    void deleteByModelIdIsNullAndCreatedAtBefore(Instant instant);

    void deleteByModelId(String modelId);
}
