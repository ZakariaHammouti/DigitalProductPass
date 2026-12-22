package org.dpp.backend.user;

import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Builder(toBuilder = true)
@Document("users") //sonst nimmt spring user also klassenname kleingeschrieben
public record AppUser(
        @Id
        String id,
        @Indexed(unique = true)
        String username,
        String password,
        Role role,
        AccountStatus accountStatus,
        @Indexed(unique = true, sparse = true)
        String email,
        String company,
        VerificationStatus verificationStatus,
        Instant createdAt,
        Instant lastLoginAt,
        String vatId,
        String commercialRegisterNumber,
        String registerCourt,
        String earNumber,
        String activationCode,
        Integer activationAttempts,
        Instant activationCodeExpiresAt,
        Boolean mustChangePassword,
        String passwordResetCode,
        Integer passwordResetAttempts,
        Instant passwordResetExpiresAt
) {
    public static final int MAX_ACTIVATION_ATTEMPTS = 5;
}
