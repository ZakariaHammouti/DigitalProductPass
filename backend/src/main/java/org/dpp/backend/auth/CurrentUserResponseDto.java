package org.dpp.backend.auth;

import org.dpp.backend.user.AccountStatus;
import org.dpp.backend.user.Role;
import org.dpp.backend.user.VerificationStatus;

public record CurrentUserResponseDto(
        String username,
        Role role,
        String email,
        String company,
        AccountStatus accountStatus,
        VerificationStatus verificationStatus,
        boolean mustChangePassword
) {
}
