package org.dpp.backend.auth;

import org.dpp.backend.exceptions.*;
import org.dpp.backend.mail.MailService;
import org.dpp.backend.user.UserRepository;
import org.dpp.backend.user.*;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final MailService mailService = mock(MailService.class);
    private final AuthService authService = new AuthService(userRepository,
            passwordEncoder, mailService);

    @Test
    void register_savesUserWithHashedPasswordAndPendingStatus() {
        when(passwordEncoder.encode("Geheim1!")).thenReturn("HASH");

        authService.register(new RegisterRequestDto(
                "testrecycler", "test@recycling.de", "Geheim1!", "Test Recycling GmbH", Role.RECYCLER,
                "DE123456789", "HRB 12345", "Amtsgericht Stuttgart", null));
        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        AppUser saved = captor.getValue();

        assertThat(saved.password()).isEqualTo("HASH");
        assertThat(saved.accountStatus()).isEqualTo(AccountStatus.PENDING);
        assertThat(saved.verificationStatus()).isEqualTo(VerificationStatus.UNVERIFIED);
        assertThat(saved.username()).isEqualTo("testrecycler");
        assertThat(saved.email()).isEqualTo("test@recycling.de");
        assertThat(saved.company()).isEqualTo("Test Recycling GmbH");
        assertThat(saved.role()).isEqualTo(Role.RECYCLER);
        assertThat(saved.id()).isNotBlank();
    }

    @Test
    void register_createsNewIdForEveryUser() {
        RegisterRequestDto dto = new RegisterRequestDto(
                "testrecycler", "test@recycling.de", "Geheim1!", "Test Recycling GmbH", Role.RECYCLER,
                "DE123456789", "HRB 12345", "Amtsgericht Stuttgart", null);

        authService.register(dto);
        authService.register(dto);

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository, times(2)).save(captor.capture());
        List<AppUser> saved = captor.getAllValues();

        assertThat(saved.get(0).id()).isNotEqualTo(saved.get(1).id());
    }

    @Test
    void register_throwsRoleNotAllowedException_whenRoleIsAdmin() {
        RegisterRequestDto dto = new RegisterRequestDto(
                "testuser", "test@test.de", "Geheim1!", "Test GmbH", Role.ADMIN,
                "DE123456789", "HRB 12345", "Amtsgericht Stuttgart", null);

        assertThatThrownBy(() -> authService.register(dto))
                .isInstanceOf(RoleNotAllowedException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void register_throwsUsernameAlreadyExistsException_whenUsernameIsTaken() {
        when(userRepository.existsByUsername("testuser")).thenReturn(true);
        RegisterRequestDto dto = new RegisterRequestDto(
                "testuser", "test@test.de", "Geheim1!", "Test GmbH", Role.RECYCLER,
                "DE123456789", "HRB 12345", "Amtsgericht Stuttgart", null);

        assertThatThrownBy(() -> authService.register(dto))
                .isInstanceOf(UsernameAlreadyExistsException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void register_throwsEmailAlreadyExistsException_whenEmailIsTaken() {
        when(userRepository.existsByEmail("test@test.de")).thenReturn(true);
        RegisterRequestDto dto = new RegisterRequestDto(
                "testuser", "test@test.de", "Geheim1!", "Test GmbH", Role.RECYCLER,
                "DE123456789", "HRB 12345", "Amtsgericht Stuttgart", null);

        assertThatThrownBy(() -> authService.register(dto))
                .isInstanceOf(EmailAlreadyExistsException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void register_setsCreatedAtToNow() {
        Instant before = Instant.now();

        authService.register(new RegisterRequestDto(
                "testrecycler", "test@recycling.de", "Geheim1!", "Test Recycling GmbH", Role.RECYCLER,
                "DE123456789", "HRB 12345", "Amtsgericht Stuttgart", null));

        Instant after = Instant.now();
        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());

        assertThat(captor.getValue().createdAt()).isBetween(before, after);
    }

    @Test
    void recordLogin_savesUserWithLastLoginAtNow() {
        AppUser user = AppUser.builder().id("1").username("hersteller").build();
        when(userRepository.findByUsername("hersteller")).thenReturn(Optional.of(user));

        Instant before = Instant.now();
        authService.recordLogin("hersteller");
        Instant after = Instant.now();

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        AppUser saved = captor.getValue();

        assertThat(saved.id()).isEqualTo("1");
        assertThat(saved.lastLoginAt()).isBetween(before, after);
    }

    @Test
    void recordLogin_throwsUserNotFoundException_whenUserDoesNotExist() {
        when(userRepository.findByUsername("unbekannt")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.recordLogin("unbekannt"))
                .isInstanceOf(UserNotFoundException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_savesCompanyProof_whenManufacturer() {
        when(passwordEncoder.encode("Geheim1!")).thenReturn("HASH");

        authService.register(new RegisterRequestDto(
                "hersteller", "info@batterie.de", "Geheim1!", "Batterie GmbH", Role.MANUFACTURER,
                "DE123456789", "HRB 12345", "Amtsgericht Stuttgart", "DE 12345678"));

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        AppUser saved = captor.getValue();

        assertThat(saved.vatId()).isEqualTo("DE123456789");
        assertThat(saved.commercialRegisterNumber()).isEqualTo("HRB 12345");
        assertThat(saved.registerCourt()).isEqualTo("Amtsgericht Stuttgart");
        assertThat(saved.earNumber()).isEqualTo("DE 12345678");
    }

    @Test
    void register_throwsEarNumberRequiredException_whenManufacturerHasNoEarNumber() {
        RegisterRequestDto dto = new RegisterRequestDto(
                "hersteller", "info@batterie.de", "Geheim1!", "Batterie GmbH", Role.MANUFACTURER,
                "DE123456789", "HRB 12345", "Amtsgericht Stuttgart", null);

        assertThatThrownBy(() -> authService.register(dto))
                .isInstanceOf(EarNumberRequiredException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_savesNoEarNumber_whenRecycler() {
        authService.register(new RegisterRequestDto(
                "testrecycler", "test@recycling.de", "Geheim1!", "Test Recycling GmbH", Role.RECYCLER,
                "DE123456789", "HRB 12345", "Amtsgericht Stuttgart", "DE 12345678"));

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());

        assertThat(captor.getValue().earNumber()).isNull();
    }

    private AppUser pendingUserWithCode(int attempts, Instant expiresAt) {
        return AppUser.builder()
                .id("1")
                .username("firma")
                .password("PW_HASH")
                .accountStatus(AccountStatus.PENDING)
                .verificationStatus(VerificationStatus.UNVERIFIED)
                .activationCode("CODE_HASH")
                .activationAttempts(attempts)
                .activationCodeExpiresAt(expiresAt)
                .build();
    }

    private void givenUserAndPassword(AppUser user) {
        when(userRepository.findByUsername("firma")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("geheim123", "PW_HASH")).thenReturn(true);
    }

    @Test
    void activate_setsActiveAndVerifiedAndClearsCode_whenCodeCorrect() {
        givenUserAndPassword(pendingUserWithCode(0, Instant.now().plus(5, ChronoUnit.DAYS)));
        when(passwordEncoder.matches("K7MP3XRT", "CODE_HASH")).thenReturn(true);

        authService.activate(new ActivateCodeRequestDto("firma", "geheim123", "K7MP3XRT"));

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        AppUser saved = captor.getValue();
        assertThat(saved.accountStatus()).isEqualTo(AccountStatus.ACTIVE);
        assertThat(saved.verificationStatus()).isEqualTo(VerificationStatus.VERIFIED);
        assertThat(saved.activationCode()).isNull();
        assertThat(saved.activationCodeExpiresAt()).isNull();
    }

    @Test
    void activate_increasesAttempts_whenCodeWrong() {
        givenUserAndPassword(pendingUserWithCode(1, Instant.now().plus(5, ChronoUnit.DAYS)));
        when(passwordEncoder.matches("FALSCH12", "CODE_HASH")).thenReturn(false);

        assertThatThrownBy(() -> authService.activate(new ActivateCodeRequestDto("firma", "geheim123", "FALSCH12")))
                .isInstanceOf(InvalidActivationCodeException.class);

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().activationAttempts()).isEqualTo(2);
        assertThat(captor.getValue().activationCode()).isEqualTo("CODE_HASH");
        assertThat(captor.getValue().accountStatus()).isEqualTo(AccountStatus.PENDING);
    }

    @Test
    void activate_deletesCode_onFifthWrongAttempt() {
        givenUserAndPassword(pendingUserWithCode(4, Instant.now().plus(5, ChronoUnit.DAYS)));
        when(passwordEncoder.matches("FALSCH12", "CODE_HASH")).thenReturn(false);

        assertThatThrownBy(() -> authService.activate(new ActivateCodeRequestDto("firma", "geheim123", "FALSCH12")))
                .isInstanceOf(InvalidActivationCodeException.class);

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().activationAttempts()).isEqualTo(5);
        assertThat(captor.getValue().activationCode()).isNull();
    }

    @Test
    void activate_throwsActivationLockedException_whenFiveAttemptsReached() {
        givenUserAndPassword(pendingUserWithCode(5, Instant.now().plus(5, ChronoUnit.DAYS)));

        assertThatThrownBy(() -> authService.activate(new ActivateCodeRequestDto("firma", "geheim123", "K7MP3XRT")))
                .isInstanceOf(ActivationLockedException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void activate_throwsNoValidActivationCodeException_whenCodeExpired() {
        givenUserAndPassword(pendingUserWithCode(0, Instant.now().minus(1, ChronoUnit.DAYS)));

        assertThatThrownBy(() -> authService.activate(new ActivateCodeRequestDto("firma", "geheim123", "K7MP3XRT")))
                .isInstanceOf(NoValidActivationCodeException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void activate_throwsNoValidActivationCodeException_whenNoCode() {
        givenUserAndPassword(pendingUserWithCode(0, null).toBuilder().activationCode(null).build());

        assertThatThrownBy(() -> authService.activate(new ActivateCodeRequestDto("firma", "geheim123", "K7MP3XRT")))
                .isInstanceOf(NoValidActivationCodeException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void activate_throwsBadCredentials_whenPasswordWrong() {
        when(userRepository.findByUsername("firma"))
                .thenReturn(Optional.of(pendingUserWithCode(0, Instant.now().plus(5, ChronoUnit.DAYS))));
        when(passwordEncoder.matches("falsch", "PW_HASH")).thenReturn(false);

        assertThatThrownBy(() -> authService.activate(new ActivateCodeRequestDto("firma", "falsch", "K7MP3XRT")))
                .isInstanceOf(BadCredentialsException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void activate_throwsBadCredentials_whenUserUnknown() {
        when(userRepository.findByUsername("niemand")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.activate(new ActivateCodeRequestDto("niemand", "geheim123", "K7MP3XRT")))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void activate_throwsApplicationNotPendingException_whenAlreadyActive() {
        givenUserAndPassword(pendingUserWithCode(0, Instant.now().plus(5, ChronoUnit.DAYS))
                .toBuilder().accountStatus(AccountStatus.ACTIVE).build());

        assertThatThrownBy(() -> authService.activate(new ActivateCodeRequestDto("firma", "geheim123", "K7MP3XRT")))
                .isInstanceOf(ApplicationNotPendingException.class);

        verify(userRepository, never()).save(any());
    }

    private AppUser activeUser() {
        return AppUser.builder()
                .id("1")
                .username("firma")
                .password("PW_HASH")
                .accountStatus(AccountStatus.ACTIVE)
                .verificationStatus(VerificationStatus.VERIFIED)
                .build();
    }

    @Test
    void changePassword_savesNewHashedPassword_whenCurrentPasswordCorrect() {
        when(userRepository.findByUsername("firma")).thenReturn(Optional.of(activeUser()));
        when(passwordEncoder.matches("alt123", "PW_HASH")).thenReturn(true);
        when(passwordEncoder.matches("neu456", "PW_HASH")).thenReturn(false);
        when(passwordEncoder.encode("neu456")).thenReturn("NEW_HASH");

        authService.changePassword("firma", new ChangePasswordRequestDto("alt123", "neu456"));

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().password()).isEqualTo("NEW_HASH");
    }

    @Test
    void changePassword_throwsWrongPasswordException_whenCurrentPasswordWrong() {
        when(userRepository.findByUsername("firma")).thenReturn(Optional.of(activeUser()));
        when(passwordEncoder.matches("falsch", "PW_HASH")).thenReturn(false);

        assertThatThrownBy(() -> authService.changePassword("firma", new ChangePasswordRequestDto("falsch", "neu456")))
                .isInstanceOf(WrongPasswordException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void changePassword_throwsSamePasswordException_whenNewEqualsOld() {
        when(userRepository.findByUsername("firma")).thenReturn(Optional.of(activeUser()));
        when(passwordEncoder.matches("alt123", "PW_HASH")).thenReturn(true);

        assertThatThrownBy(() -> authService.changePassword("firma", new ChangePasswordRequestDto("alt123", "alt123")))
                .isInstanceOf(SamePasswordException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void changePassword_throwsUserNotFoundException_whenUserUnknown() {
        when(userRepository.findByUsername("firma")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.changePassword("firma", new ChangePasswordRequestDto("alt123", "neu456")))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void changePassword_throwsAdminPasswordChangeNotAllowedException_whenAdmin() {
        AppUser admin = activeUser().toBuilder().role(Role.ADMIN).build();
        when(userRepository.findByUsername("firma")).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> authService.changePassword("firma", new ChangePasswordRequestDto("alt123", "NeuesPw1!")))
                .isInstanceOf(AdminPasswordChangeNotAllowedException.class);

        verify(passwordEncoder, never()).matches(any(), any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void changePassword_clearsMustChangePassword() {
        AppUser authority = activeUser().toBuilder().role(Role.AUTHORITY).mustChangePassword(true).build();

        when(userRepository.findByUsername("firma")).thenReturn(Optional.of(authority));
        when(passwordEncoder.matches("Start123!", "PW_HASH")).thenReturn(true);
        when(passwordEncoder.matches("NeuesPw1!", "PW_HASH")).thenReturn(false);
        when(passwordEncoder.encode("NeuesPw1!")).thenReturn("NEW_HASH");

        authService.changePassword("firma", new ChangePasswordRequestDto("Start123!", "NeuesPw1!"));

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().mustChangePassword()).isFalse();
    }

    @Test
    void changePassword_keepsMustChangePasswordNull_whenNotAuthority() {
        AppUser manufacturer = activeUser().toBuilder().role(Role.MANUFACTURER).build();
        when(userRepository.findByUsername("firma")).thenReturn(Optional.of(manufacturer));
        when(passwordEncoder.matches("alt123", "PW_HASH")).thenReturn(true);
        when(passwordEncoder.matches("NeuesPw1!", "PW_HASH")).thenReturn(false);
        when(passwordEncoder.encode("NeuesPw1!")).thenReturn("NEW_HASH");

        authService.changePassword("firma", new ChangePasswordRequestDto("alt123", "NeuesPw1!"));

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().mustChangePassword()).isNull();
    }

    @Test
    void register_notifiesAdminAfterSave() {
        authService.register(new RegisterRequestDto(
                "testrecycler", "test@recycling.de", "Geheim1!", "Test Recycling GmbH", Role.RECYCLER,
                "DE123456789", "HRB 12345", "Amtsgericht Stuttgart", null));

        InOrder inOrder = inOrder(userRepository, mailService);
        inOrder.verify(userRepository).save(any(AppUser.class));
        inOrder.verify(mailService).notifyAdminAboutApplication(any(AppUser.class));
    }

    @Test
    void register_sendsNoMail_whenUsernameIsTaken() {
        when(userRepository.existsByUsername("testrecycler")).thenReturn(true);
        RegisterRequestDto dto = new RegisterRequestDto(
                "testrecycler", "test@recycling.de", "Geheim1!", "Test Recycling GmbH", Role.RECYCLER,
                "DE123456789", "HRB 12345", "Amtsgericht Stuttgart", null);

        assertThatThrownBy(() -> authService.register(dto))
                .isInstanceOf(UsernameAlreadyExistsException.class);

        verify(mailService, never()).notifyAdminAboutApplication(any());
    }

    private AppUser.AppUserBuilder userWithResetCode() {
        return AppUser.builder()
                .id("1")
                .username("firma")
                .email("firma@firma.test")
                .password("OLD_HASH")
                .role(Role.MANUFACTURER)
                .accountStatus(AccountStatus.ACTIVE)
                .passwordResetCode("CODE_HASH")
                .passwordResetAttempts(0)
                .passwordResetExpiresAt(Instant.now().plus(10, ChronoUnit.MINUTES));
    }

    private AppUser savedUser() {
        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        return captor.getValue();
    }

    private void assertNoResetCodeSent() {
        authService.requestPasswordReset(new ForgotPasswordRequestDto("firma@firma.test"));

        verify(userRepository, never()).save(any());
        verify(mailService, never()).sendPasswordResetCode(any(), any());
    }

    private void assertResetRejected() {
        ResetPasswordRequestDto dto =
                new ResetPasswordRequestDto("firma@firma.test", "RICHTIG1", "NeuesPw1!");

        assertThatThrownBy(() -> authService.resetPassword(dto))
                .isInstanceOf(InvalidResetCodeException.class);

        verify(mailService, never()).sendPasswordChangedInfo(any());
    }

    @Test
    void requestPasswordReset_savesHashAndSendsCode() {
        when(userRepository.findByEmail("firma@firma.test")).thenReturn(Optional.of(
                userWithResetCode().passwordResetCode(null).passwordResetExpiresAt(null).build()));
        when(passwordEncoder.encode(any())).thenReturn("NEW_CODE_HASH");

        authService.requestPasswordReset(new ForgotPasswordRequestDto("firma@firma.test"));

        ArgumentCaptor<String> code = ArgumentCaptor.forClass(String.class);
        verify(mailService).sendPasswordResetCode(any(AppUser.class), code.capture());
        verify(passwordEncoder).encode(code.getValue());

        AppUser saved = savedUser();
        assertThat(code.getValue()).hasSize(8);
        assertThat(saved.passwordResetCode()).isEqualTo("NEW_CODE_HASH");
        assertThat(saved.passwordResetAttempts()).isZero();
        assertThat(saved.passwordResetExpiresAt()).isBetween(
                Instant.now().plus(14, ChronoUnit.MINUTES), Instant.now().plus(15, ChronoUnit.MINUTES));
        assertThat(saved.password()).isEqualTo("OLD_HASH");
    }

    @Test
    void requestPasswordReset_doesNothing_whenEmailUnknown() {
        when(userRepository.findByEmail("firma@firma.test")).thenReturn(Optional.empty());

        assertNoResetCodeSent();
    }

    @Test
    void requestPasswordReset_doesNothing_whenAdmin() {
        when(userRepository.findByEmail("firma@firma.test")).thenReturn(Optional.of(
                userWithResetCode().role(Role.ADMIN).build()));

        assertNoResetCodeSent();
    }

    @Test
    void requestPasswordReset_doesNothing_whenLocked() {
        when(userRepository.findByEmail("firma@firma.test")).thenReturn(Optional.of(
                userWithResetCode().accountStatus(AccountStatus.LOCKED).build()));

        assertNoResetCodeSent();
    }

    @Test
    void requestPasswordReset_doesNothing_whenLastCodeIsYoungerThanOneMinute() {
        when(userRepository.findByEmail("firma@firma.test")).thenReturn(Optional.of(
                userWithResetCode()
                        .passwordResetExpiresAt(Instant.now().plusSeconds(14 * 60 + 30))
                        .build()));

        assertNoResetCodeSent();
    }

    @Test
    void resetPassword_savesNewPasswordAndClearsCode() {
        when(userRepository.findByEmail("firma@firma.test"))
                .thenReturn(Optional.of(userWithResetCode().build()));
        when(passwordEncoder.matches("RICHTIG1", "CODE_HASH")).thenReturn(true);
        when(passwordEncoder.encode("NeuesPw1!")).thenReturn("NEW_HASH");

        authService.resetPassword(
                new ResetPasswordRequestDto("firma@firma.test", "RICHTIG1", "NeuesPw1!"));

        AppUser saved = savedUser();
        assertThat(saved.password()).isEqualTo("NEW_HASH");
        assertThat(saved.passwordResetCode()).isNull();
        assertThat(saved.passwordResetAttempts()).isNull();
        assertThat(saved.passwordResetExpiresAt()).isNull();
        assertThat(saved.mustChangePassword()).isNull();
        verify(mailService).sendPasswordChangedInfo(any(AppUser.class));
    }

    @Test
    void resetPassword_clearsMustChangePassword_whenAuthority() {
        when(userRepository.findByEmail("firma@firma.test")).thenReturn(Optional.of(
                userWithResetCode().role(Role.AUTHORITY).mustChangePassword(true).build()));
        when(passwordEncoder.matches("RICHTIG1", "CODE_HASH")).thenReturn(true);

        authService.resetPassword(
                new ResetPasswordRequestDto("firma@firma.test", "RICHTIG1", "NeuesPw1!"));

        assertThat(savedUser().mustChangePassword()).isFalse();
    }

    @Test
    void resetPassword_keepsAccountStatus_whenPending() {
        when(userRepository.findByEmail("firma@firma.test")).thenReturn(Optional.of(
                userWithResetCode().accountStatus(AccountStatus.PENDING).build()));
        when(passwordEncoder.matches("RICHTIG1", "CODE_HASH")).thenReturn(true);

        authService.resetPassword(
                new ResetPasswordRequestDto("firma@firma.test", "RICHTIG1", "NeuesPw1!"));

        assertThat(savedUser().accountStatus()).isEqualTo(AccountStatus.PENDING);
    }

    @Test
    void resetPassword_countsAttempt_whenCodeIsWrong() {
        when(userRepository.findByEmail("firma@firma.test"))
                .thenReturn(Optional.of(userWithResetCode().build()));

        assertResetRejected();

        AppUser saved = savedUser();
        assertThat(saved.passwordResetAttempts()).isEqualTo(1);
        assertThat(saved.passwordResetCode()).isEqualTo("CODE_HASH");
        assertThat(saved.password()).isEqualTo("OLD_HASH");
    }

    @Test
    void resetPassword_deletesCode_afterFifthWrongAttempt() {
        when(userRepository.findByEmail("firma@firma.test")).thenReturn(Optional.of(
                userWithResetCode().passwordResetAttempts(4).build()));

        assertResetRejected();

        assertThat(savedUser().passwordResetCode()).isNull();
    }

    @Test
    void resetPassword_throwsInvalidResetCode_whenCodeIsExpired() {
        when(userRepository.findByEmail("firma@firma.test")).thenReturn(Optional.of(
                userWithResetCode()
                        .passwordResetExpiresAt(Instant.now().minusSeconds(1))
                        .build()));
        when(passwordEncoder.matches("RICHTIG1", "CODE_HASH")).thenReturn(true);

        assertResetRejected();
        verify(userRepository, never()).save(any());
    }

    @Test
    void resetPassword_throwsInvalidResetCode_whenNoCodeRequested() {
        when(userRepository.findByEmail("firma@firma.test")).thenReturn(Optional.of(
                userWithResetCode().passwordResetCode(null).passwordResetExpiresAt(null).build()));

        assertResetRejected();
        verify(userRepository, never()).save(any());
    }

    @Test
    void resetPassword_throwsInvalidResetCode_whenEmailUnknown() {
        when(userRepository.findByEmail("firma@firma.test")).thenReturn(Optional.empty());

        assertResetRejected();
    }

    @Test
    void resetPassword_throwsInvalidResetCode_whenAdmin() {
        when(userRepository.findByEmail("firma@firma.test")).thenReturn(Optional.of(
                userWithResetCode().role(Role.ADMIN).build()));
        when(passwordEncoder.matches("RICHTIG1", "CODE_HASH")).thenReturn(true);

        assertResetRejected();
        verify(userRepository, never()).save(any());
    }

    @Test
    void resetPassword_throwsInvalidResetCode_whenLocked() {
        when(userRepository.findByEmail("firma@firma.test")).thenReturn(Optional.of(
                userWithResetCode().accountStatus(AccountStatus.LOCKED).build()));
        when(passwordEncoder.matches("RICHTIG1", "CODE_HASH")).thenReturn(true);

        assertResetRejected();
        verify(userRepository, never()).save(any());
    }

    @Test
    void resetPassword_throwsSamePassword_whenPasswordUnchanged() {
        when(userRepository.findByEmail("firma@firma.test"))
                .thenReturn(Optional.of(userWithResetCode().build()));
        when(passwordEncoder.matches("RICHTIG1", "CODE_HASH")).thenReturn(true);
        when(passwordEncoder.matches("AltesPw1!", "OLD_HASH")).thenReturn(true);
        ResetPasswordRequestDto dto =
                new ResetPasswordRequestDto("firma@firma.test", "RICHTIG1", "AltesPw1!");

        assertThatThrownBy(() -> authService.resetPassword(dto))
                .isInstanceOf(SamePasswordException.class);

        verify(userRepository, never()).save(any());
        verify(mailService, never()).sendPasswordChangedInfo(any());
    }
}
