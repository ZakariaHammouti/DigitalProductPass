package org.dpp.backend.adminlogs.postgres;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AdminActionEntityRepository extends JpaRepository<AdminActionEntity, String> {

    List<AdminActionEntity> findAllByOrderByCreatedAtDesc();
}
