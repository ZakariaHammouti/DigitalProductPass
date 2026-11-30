package org.dpp.backend.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.dpp.backend.help.MaxBytes;
import org.dpp.backend.user.AccountStatus;
import org.dpp.backend.user.Role;
import org.dpp.backend.user.VerificationStatus;

import java.time.Instant;

public record ApplicationResponseDto(
        String id,
        String username,
        String company,
        Role role,
        VerificationStatus verificationStatus,
        Instant createdAt
) {
}
