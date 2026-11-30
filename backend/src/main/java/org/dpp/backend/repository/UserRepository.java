package org.dpp.backend.repository;

import org.dpp.backend.admin.ApplicationResponseDto;
import org.dpp.backend.user.AccountStatus;
import org.dpp.backend.user.Role;
import org.dpp.backend.user.AppUser;
import org.springframework.data.mongodb.core.aggregation.AggregationExpression;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends MongoRepository<AppUser, String> {

    boolean existsByRole(Role role);

    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    List<AppUser> findByAccountStatus(AccountStatus accountStatus);
}
