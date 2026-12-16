package org.dpp.backend.aisuggestions;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface DatasheetUploadRepository extends MongoRepository<DatasheetUpload, String> {

    Optional<DatasheetUpload> findByIdAndManufacturerIdAndModelIdIsNull(String id, String manufacturerId);
}