package org.dpp.backend.service;

import org.dpp.backend.admin.ApplicationResponseDto;
import org.dpp.backend.exceptions.*;
import org.dpp.backend.repository.UserRepository;
import org.dpp.backend.user.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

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
                .email("test@recycling.de")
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
                "1", "testrecycler", "test@recycling.de", "Test Recycling GmbH", Role.RECYCLER,
                VerificationStatus.UNVERIFIED, created));
    }

    @Test
    void approve_setsStatusToActive() {
        AppUser pending = AppUser.builder()
                .id("1")
                .username("testrecycler")
                .role(Role.RECYCLER)
                .accountStatus(AccountStatus.PENDING)
                .build();
        when(userRepository.findById("1")).thenReturn(Optional.of(pending));

        adminService.approve("1");

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().accountStatus()).isEqualTo(AccountStatus.ACTIVE);
        assertThat(captor.getValue().username()).isEqualTo("testrecycler");
    }

    @Test
    void approve_throwsUserNotFoundException_whenIdUnknown() {
        when(userRepository.findById("x")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminService.approve("x"))
                .isInstanceOf(UserNotFoundException.class);

        verify(userRepository, never()).save(any());
    }

    @ParameterizedTest
    @EnumSource(value = AccountStatus.class, names = {"ACTIVE", "REJECTED", "LOCKED"})
    void approve_throwsApplicationNotPendingException_whenNotPending(AccountStatus status) {
        AppUser user = AppUser.builder().id("1").accountStatus(status).build();
        when(userRepository.findById("1")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> adminService.approve("1"))
                .isInstanceOf(ApplicationNotPendingException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void reject_setsStatusToRejected() {
        AppUser pending = AppUser.builder()
                .id("1")
                .username("testrecycler")
                .role(Role.RECYCLER)
                .accountStatus(AccountStatus.PENDING)
                .build();
        when(userRepository.findById("1")).thenReturn(Optional.of(pending));

        adminService.reject("1");

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().accountStatus()).isEqualTo(AccountStatus.REJECTED);
        assertThat(captor.getValue().username()).isEqualTo("testrecycler");
    }

    @Test
    void reject_throwsUserNotFoundException_whenIdUnknown() {
        when(userRepository.findById("x")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminService.reject("x"))
                .isInstanceOf(UserNotFoundException.class);

        verify(userRepository, never()).save(any());
    }

    @ParameterizedTest
    @EnumSource(value = AccountStatus.class, names = {"ACTIVE", "REJECTED", "LOCKED"})
    void reject_throwsApplicationNotPendingException_whenNotPending(AccountStatus status) {
        AppUser user = AppUser.builder().id("1").accountStatus(status).build();
        when(userRepository.findById("1")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> adminService.reject("1"))
                .isInstanceOf(ApplicationNotPendingException.class);

        verify(userRepository, never()).save(any());
    }

}