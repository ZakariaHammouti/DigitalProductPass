package org.dpp.backend.service;

import org.dpp.backend.admin.ApplicationResponseDto;
import org.dpp.backend.exceptions.EmailAlreadyExistsException;
import org.dpp.backend.exceptions.RoleNotAllowedException;
import org.dpp.backend.exceptions.UsernameAlreadyExistsException;
import org.dpp.backend.repository.UserRepository;
import org.dpp.backend.user.*;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;


public class AdminServiceTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final AdminService adminService = new AdminService(userRepository);

    @Test
    void getPendingApplications_returnsPendingUsersAsDto() {
        Instant created = Instant.parse("2026-11-30T10:00:00Z");
        AppUser pending = AppUser.builder()
                .id("1")
                .username("testrecycler")
                .password("HASH")
                .company("Test Recycling GmbH")
                .role(Role.RECYCLER)
                .accountStatus(AccountStatus.PENDING)
                .verificationStatus(VerificationStatus.UNVERIFIED)
                .createdAt(created)
                .build();
        when(userRepository.findByAccountStatus(AccountStatus.PENDING)).thenReturn(List.of(pending));

        List<ApplicationResponseDto> result = adminService.getPendingApplications();

        assertThat(result).containsExactly(new ApplicationResponseDto(
                "1", "testrecycler", "Test Recycling GmbH", Role.RECYCLER,
                VerificationStatus.UNVERIFIED, created));
    }
}