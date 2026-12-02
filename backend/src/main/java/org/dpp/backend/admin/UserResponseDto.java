package org.dpp.backend.admin;

import lombok.Builder;
import org.dpp.backend.user.AccountStatus;
import org.dpp.backend.user.Role;
import org.dpp.backend.user.VerificationStatus;

public record UserResponseDto(
        String id,
        String username,
        Role role,
        AccountStatus accountStatus,
        String email,
        String company,
        VerificationStatus verificationStatus
) {
}
