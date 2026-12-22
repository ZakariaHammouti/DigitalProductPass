package org.dpp.backend.admin;

import org.dpp.backend.adminlogs.AdminActionService;
import org.dpp.backend.exceptions.*;
import org.dpp.backend.user.UserRepository;
import org.dpp.backend.user.*;
import org.dpp.backend.vies.VatCheckStatus;
import org.dpp.backend.vies.ViesClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;

import org.dpp.backend.adminlogs.AdminActionType;
import org.mockito.InOrder;


public class AdminServiceTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final ViesClient viesClient = mock(ViesClient.class);
    private final AdminActionService adminActionService = mock(AdminActionService.class);
    private final AdminService adminService = new AdminService(userRepository, passwordEncoder,
            viesClient, adminActionService);

    @Test
    void getPendingApplications_returnsPendingUsersAsDto() {
        Instant created = Instant.parse("2026-11-30T10:00:00Z");
        Instant expires = Instant.parse("2026-12-10T10:00:00Z");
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
                .vatId("DE123456789")
                .commercialRegisterNumber("HRB 12345")
                .registerCourt("Amtsgericht Stuttgart")
                .activationCode("CODE_HASH")
                .activationAttempts(2)
                .activationCodeExpiresAt(expires)
                .build();
        when(userRepository.findByAccountStatus(AccountStatus.PENDING)).thenReturn(List.of(pending));

        List<ApplicationResponseDto> result = adminService.getPendingApplications();

        assertThat(result).containsExactly(new ApplicationResponseDto(
                "1", "testrecycler", "test@recycling.de", "Test Recycling GmbH", Role.RECYCLER,
                VerificationStatus.UNVERIFIED, created,
                "DE123456789", "HRB 12345", "Amtsgericht Stuttgart", null,
                expires, 2));
    }

    @Test
    void reject_deletesUser() {
        AppUser pending = AppUser.builder()
                .id("1")
                .username("testrecycler")
                .role(Role.RECYCLER)
                .accountStatus(AccountStatus.PENDING)
                .build();
        when(userRepository.findById("1")).thenReturn(Optional.of(pending));

        adminService.reject("1");

        verify(userRepository).delete(pending);
        verify(userRepository, never()).save(any());
    }

    @Test
    void reject_throwsUserNotFoundException_whenIdUnknown() {
        when(userRepository.findById("x")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminService.reject("x"))
                .isInstanceOf(UserNotFoundException.class);

        verify(userRepository, never()).save(any());
        verify(userRepository, never()).delete(any());
    }

    @ParameterizedTest
    @EnumSource(value = AccountStatus.class, names = {"ACTIVE", "REJECTED", "LOCKED"})
    void reject_throwsApplicationNotPendingException_whenNotPending(AccountStatus status) {
        AppUser user = AppUser.builder().id("1").accountStatus(status).build();
        when(userRepository.findById("1")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> adminService.reject("1"))
                .isInstanceOf(ApplicationNotPendingException.class);

        verify(userRepository, never()).save(any());
        verify(userRepository, never()).delete(any());
    }

    @Test
    void createActivationCode_savesHashAndReturnsPlainCode() {
        AppUser pending = AppUser.builder().id("1").accountStatus(AccountStatus.PENDING).build();
        when(userRepository.findById("1")).thenReturn(Optional.of(pending));
        when(passwordEncoder.encode(anyString())).thenReturn("HASH");

        String code = adminService.createActivationCode("1");

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        AppUser saved = captor.getValue();

        assertThat(code).hasSize(8).isNotEqualTo("HASH");
        verify(passwordEncoder).encode(code);
        assertThat(saved.activationCode()).isEqualTo("HASH");
        assertThat(saved.activationAttempts()).isZero();
        assertThat(saved.activationCodeExpiresAt())
                .isAfter(Instant.now().plus(9, ChronoUnit.DAYS))
                .isBefore(Instant.now().plus(11, ChronoUnit.DAYS));
    }

    @Test
    void createActivationCode_throwsUserNotFoundException_whenIdUnknown() {
        when(userRepository.findById("x")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminService.createActivationCode("x"))
                .isInstanceOf(UserNotFoundException.class);

        verify(userRepository, never()).save(any());
    }

    @ParameterizedTest
    @EnumSource(value = AccountStatus.class, names = {"ACTIVE", "LOCKED"})
    void createActivationCode_throwsApplicationNotPendingException_whenNotPending(AccountStatus status) {
        AppUser user = AppUser.builder().id("1").accountStatus(status).build();
        when(userRepository.findById("1")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> adminService.createActivationCode("1"))
                .isInstanceOf(ApplicationNotPendingException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void createActivationCode_resetsAttempts_afterFiveFailedAttempts() {
        AppUser user = AppUser.builder().id("1")
                .accountStatus(AccountStatus.PENDING)
                .activationAttempts(5)
                .build();
        when(userRepository.findById("1")).thenReturn(Optional.of(user));
        when(passwordEncoder.encode(anyString())).thenReturn("HASH");

        String code = adminService.createActivationCode("1");

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        assertThat(code).hasSize(8);
        assertThat(captor.getValue().activationAttempts()).isZero();
        assertThat(captor.getValue().activationCode()).isEqualTo("HASH");
    }

    @Test
    void getAllUsers_returnsAllUsersAsDto() {
        Instant lastLogin = Instant.parse("2026-12-18T09:00:00Z");
        AppUser active = AppUser.builder()
                .id("1").username("aktiv").password("HASH")
                .email("aktiv@test.de").company("Aktiv GmbH")
                .role(Role.MANUFACTURER).accountStatus(AccountStatus.ACTIVE)
                .verificationStatus(VerificationStatus.UNVERIFIED)
                .lastLoginAt(lastLogin)
                .build();
        AppUser locked = AppUser.builder()
                .id("2").username("gesperrt").password("HASH")
                .email("gesperrt@test.de").company("Gesperrt GmbH")
                .role(Role.RECYCLER).accountStatus(AccountStatus.LOCKED)
                .verificationStatus(VerificationStatus.VERIFIED)
                .build();
        when(userRepository.findAll()).thenReturn(List.of(active, locked));

        List<UserResponseDto> result = adminService.getAllUsers();

        assertThat(result).containsExactly(
                new UserResponseDto("1", "aktiv", Role.MANUFACTURER, AccountStatus.ACTIVE,
                        "aktiv@test.de", "Aktiv GmbH", VerificationStatus.UNVERIFIED, lastLogin),
                new UserResponseDto("2", "gesperrt", Role.RECYCLER, AccountStatus.LOCKED,
                        "gesperrt@test.de", "Gesperrt GmbH"
                        , VerificationStatus.VERIFIED, null));
    }

    @Test
    void lockUser_setsStatusToLocked() {
        AppUser active = AppUser.builder().id("1").username("aktiv")
                .accountStatus(AccountStatus.ACTIVE).build();
        when(userRepository.findById("1")).thenReturn(Optional.of(active));

        adminService.lockUser("1");

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().accountStatus()).isEqualTo(AccountStatus.LOCKED);
        assertThat(captor.getValue().username()).isEqualTo("aktiv");
    }

    @Test
    void lockUser_throwsUserNotFoundException_whenIdUnknown() {
        when(userRepository.findById("x")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminService.lockUser("x"))
                .isInstanceOf(UserNotFoundException.class);

        verify(userRepository, never()).save(any());
    }

    @ParameterizedTest
    @EnumSource(value = AccountStatus.class, names = {"LOCKED", "PENDING", "REJECTED"})
    void lockUser_throwsStatusChangeNotAllowedException_whenNotActive(AccountStatus status) {
        AppUser user = AppUser.builder().id("1").accountStatus(status).build();
        when(userRepository.findById("1")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> adminService.lockUser("1"))
                .isInstanceOf(StatusChangeNotAllowedException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void unlockUser_setsStatusToActive() {
        AppUser locked = AppUser.builder().id("1").username("gesperrt")
                .accountStatus(AccountStatus.LOCKED).build();
        when(userRepository.findById("1")).thenReturn(Optional.of(locked));

        adminService.unlockUser("1");

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().accountStatus()).isEqualTo(AccountStatus.ACTIVE);
        assertThat(captor.getValue().username()).isEqualTo("gesperrt");
    }

    @Test
    void unlockUser_throwsUserNotFoundException_whenIdUnknown() {
        when(userRepository.findById("x")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminService.unlockUser("x"))
                .isInstanceOf(UserNotFoundException.class);

        verify(userRepository, never()).save(any());
    }

    @ParameterizedTest
    @EnumSource(value = AccountStatus.class, names = {"ACTIVE", "PENDING", "REJECTED"})
    void unlockUser_throwsStatusChangeNotAllowedException_whenNotLocked(AccountStatus status) {
        AppUser user = AppUser.builder().id("1").accountStatus(status).build();
        when(userRepository.findById("1")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> adminService.unlockUser("1"))
                .isInstanceOf(StatusChangeNotAllowedException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void lockUser_throwsAdminNotLockableException_whenUserIsAdmin() {
        AppUser admin = AppUser.builder().id("1").username("admin")
                .role(Role.ADMIN).accountStatus(AccountStatus.ACTIVE).build();
        when(userRepository.findById("1")).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> adminService.lockUser("1"))
                .isInstanceOf(AdminNotLockableException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void createAuthority_savesActiveUnverifiedAuthority() {
        CreateAuthorityRequestDto dto = new CreateAuthorityRequestDto(
                "kba", "kba@behoerde.de", "Start123!", "Kraftfahrt-Bundesamt");
        when(passwordEncoder.encode("Start123!")).thenReturn("HASH");

        adminService.createAuthority(dto);

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        AppUser saved = captor.getValue();
        assertThat(saved.username()).isEqualTo("kba");
        assertThat(saved.email()).isEqualTo("kba@behoerde.de");
        assertThat(saved.company()).isEqualTo("Kraftfahrt-Bundesamt");
        assertThat(saved.password()).isEqualTo("HASH");
        assertThat(saved.role()).isEqualTo(Role.AUTHORITY);
        assertThat(saved.accountStatus()).isEqualTo(AccountStatus.ACTIVE);
        assertThat(saved.verificationStatus()).isEqualTo(VerificationStatus.VERIFIED);
        assertThat(saved.id()).isNotNull();
        assertThat(saved.mustChangePassword()).isTrue();
        assertThat(saved.createdAt()).isNotNull();
    }

    @Test
    void createAuthority_throwsUsernameAlreadyExistsException_whenUsernameTaken() {
        CreateAuthorityRequestDto dto = new CreateAuthorityRequestDto(
                "kba", "kba@behoerde.de", "Start123!", "Kraftfahrt-Bundesamt");
        when(userRepository.existsByUsername("kba")).thenReturn(true);

        assertThatThrownBy(() -> adminService.createAuthority(dto))
                .isInstanceOf(UsernameAlreadyExistsException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void createAuthority_throwsEmailAlreadyExistsException_whenEmailTaken() {
        CreateAuthorityRequestDto dto = new CreateAuthorityRequestDto(
                "kba", "kba@behoerde.de", "Start123!", "Kraftfahrt-Bundesamt");
        when(userRepository.existsByEmail("kba@behoerde.de")).thenReturn(true);

        assertThatThrownBy(() -> adminService.createAuthority(dto))
                .isInstanceOf(EmailAlreadyExistsException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void checkVatId_returnsStatusFromVies() {
        AppUser user = AppUser.builder().id("1").vatId("DE123456789")
                .accountStatus(AccountStatus.PENDING).build();
        when(userRepository.findById("1")).thenReturn(Optional.of(user));
        when(viesClient.check("DE123456789")).thenReturn(VatCheckStatus.VALID);

        assertThat(adminService.checkVatId("1")).isEqualTo(VatCheckStatus.VALID);
    }

    @Test
    void checkVatId_throwsUserNotFoundException_whenIdUnknown() {
        when(userRepository.findById("x")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminService.checkVatId("x"))
                .isInstanceOf(UserNotFoundException.class);

        verify(viesClient, never()).check(any());
    }

    @Test
    void reject_recordsActionAfterDelete() {
        AppUser pending = AppUser.builder().id("1").accountStatus(AccountStatus.PENDING).build();
        when(userRepository.findById("1")).thenReturn(Optional.of(pending));

        adminService.reject("1");

        InOrder order = inOrder(userRepository, adminActionService);
        order.verify(userRepository).delete(pending);
        order.verify(adminActionService).recordAction(AdminActionType.REJECT, pending);
    }

    @Test
    void lockUser_recordsAction() {
        AppUser active = AppUser.builder().id("1").accountStatus(AccountStatus.ACTIVE).build();
        when(userRepository.findById("1")).thenReturn(Optional.of(active));

        adminService.lockUser("1");

        verify(adminActionService).recordAction(AdminActionType.LOCK_USER, active);
    }

    @Test
    void unlockUser_recordsAction() {
        AppUser locked = AppUser.builder().id("1").accountStatus(AccountStatus.LOCKED).build();
        when(userRepository.findById("1")).thenReturn(Optional.of(locked));

        adminService.unlockUser("1");

        verify(adminActionService).recordAction(AdminActionType.UNLOCK_USER, locked);
    }

    @Test
    void createActivationCode_recordsAction() {
        AppUser pending = AppUser.builder().id("1").accountStatus(AccountStatus.PENDING).build();
        when(userRepository.findById("1")).thenReturn(Optional.of(pending));

        adminService.createActivationCode("1");

        verify(adminActionService).recordAction(AdminActionType.CREATE_ACTIVATION_CODE, pending);
    }

    @Test
    void createAuthority_recordsActionWithNewAccount() {
        adminService.createAuthority(new CreateAuthorityRequestDto(
                "kba", "kba@behoerde.de", "Start123!", "Kraftfahrt-Bundesamt"));

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(adminActionService).recordAction(eq(AdminActionType.CREATE_AUTHORITY), captor.capture());
        assertThat(captor.getValue().username()).isEqualTo("kba");
    }

    @Test
    void lockUser_recordsNothing_whenUserIsAdmin() {
        AppUser admin = AppUser.builder().id("1").role(Role.ADMIN)
                .accountStatus(AccountStatus.ACTIVE).build();
        when(userRepository.findById("1")).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> adminService.lockUser("1"))
                .isInstanceOf(AdminNotLockableException.class);

        verifyNoInteractions(adminActionService);
    }

    @Test
    void lockUser_recordsNothing_whenSaveFails() {
        AppUser active = AppUser.builder().id("1").accountStatus(AccountStatus.ACTIVE).build();
        when(userRepository.findById("1")).thenReturn(Optional.of(active));
        when(userRepository.save(any())).thenThrow(new RuntimeException("DB nicht erreichbar"));

        assertThatThrownBy(() -> adminService.lockUser("1"))
                .isInstanceOf(RuntimeException.class);

        verifyNoInteractions(adminActionService);
    }
}
