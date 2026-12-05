package org.dpp.backend.user;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends MongoRepository<AppUser, String> {

    boolean existsByRole(Role role);

    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    List<AppUser> findByAccountStatus(AccountStatus accountStatus);

    AppUser findByIdAndManufacturerId(String id, String id1);
}
