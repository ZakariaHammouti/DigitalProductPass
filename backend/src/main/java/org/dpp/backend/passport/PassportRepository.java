package org.dpp.backend.passport;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface PassportRepository extends MongoRepository<Passport, String> {
    boolean existsByModelIdAndSerialNumber(String modelId, String serialNumber);
}
