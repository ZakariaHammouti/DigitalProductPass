package org.dpp.backend.repository;

import org.dpp.backend.model.ProductModel;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProductModelRepository  extends MongoRepository<ProductModel, String> {

}