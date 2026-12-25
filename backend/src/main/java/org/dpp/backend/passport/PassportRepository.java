package org.dpp.backend.passport;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface PassportRepository extends MongoRepository<Passport, String> {
    boolean existsByModelIdAndSerialNumber(String modelId, String serialNumber);

    List<Passport> findAllByManufacturerId(String id);

    boolean existsByModelId(String modelId);

    Optional<Passport> findByPredecessorId(String predecessorId);

    Optional<Passport> findByIdAndManufacturerId(String id, String manufacturerId);
}
