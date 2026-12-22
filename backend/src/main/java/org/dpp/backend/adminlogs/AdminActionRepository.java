package org.dpp.backend.adminlogs;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AdminActionRepository extends MongoRepository<AdminAction, String> {
    List<AdminAction> findAllByOrderByCreatedAtDesc();
}
