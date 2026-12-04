package org.dpp.backend.user;

import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Builder(toBuilder = true)
@Document("users") //sonst nimmt spring user also klassenname kleingeschrieben
public record AppUser(
        @Id
        String id,
        String username,
        String password,
        Role role,
        AccountStatus accountStatus,
        String email,
        String company,
        VerificationStatus verificationStatus,
        Instant createdAt
) {
}
