package org.dpp.backend.admin;

import org.dpp.backend.user.Role;
import org.dpp.backend.user.VerificationStatus;

import java.time.Instant;

public record ApplicationResponseDto(
        String id,
        String username,
        String email,
        String company,
        Role role,
        VerificationStatus verificationStatus,
        Instant createdAt,
        String vatId,
        String commercialRegisterNumber,
        String registerCourt,
        String earNumber,
        Instant activationCodeExpiresAt,
        int activationAttempts
) {
}
