package org.dpp.backend.adminlogs.postgres;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TargetUserRepository extends JpaRepository<TargetUser, String> {
}
