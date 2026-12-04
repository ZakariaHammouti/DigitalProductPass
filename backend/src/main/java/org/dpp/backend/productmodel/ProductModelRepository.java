package org.dpp.backend.productmodel;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ProductModelRepository extends MongoRepository<ProductModel, String> {
    List<ProductModel> findAllByManufacturerId(String manufacturerId);

    Optional<ProductModel> findByIdAndManufacturerId(String id, String manufacturerId);
}
