package org.dpp.backend.auth;

import org.dpp.backend.exceptions.*;
import org.dpp.backend.mail.MailService;
import org.dpp.backend.security.CodeGenerator;
import org.dpp.backend.user.*;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       MailService mailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailService = mailService;
    }

    public void register(RegisterRequestDto registerRequestDto) {

        if (registerRequestDto.role() != Role.MANUFACTURER
                && registerRequestDto.role() != Role.RECYCLER
                && registerRequestDto.role() != Role.SECOND_LIFE) {
            throw new RoleNotAllowedException();
        }

        if (registerRequestDto.role() == Role.MANUFACTURER
                && (registerRequestDto.earNumber() == null || registerRequestDto.earNumber().isBlank())) {
            throw new EarNumberRequiredException();
        }

        if (userRepository.existsByUsername(registerRequestDto.username())) {
            throw new UsernameAlreadyExistsException();
        }
        if (userRepository.existsByEmail(registerRequestDto.email())) {
            throw new EmailAlreadyExistsException();
        }

        AppUser user = AppUser.builder()
                .id(UUID.randomUUID().toString())
                .username(registerRequestDto.username())
                .email(registerRequestDto.email())
                .password(passwordEncoder.encode(registerRequestDto.password()))
                .role(registerRequestDto.role())
                .accountStatus(AccountStatus.PENDING)
                .company(registerRequestDto.company())
                .verificationStatus(VerificationStatus.UNVERIFIED)
                .createdAt(Instant.now())
                .vatId(registerRequestDto.vatId())
                .commercialRegisterNumber(registerRequestDto.commercialRegisterNumber())
                .registerCourt(registerRequestDto.registerCourt())
                .earNumber(registerRequestDto.role() == Role.MANUFACTURER ?
                        registerRequestDto.earNumber() : null)
                .activationAttempts(0)
                .build();

        userRepository.save(user);

        mailService.notifyAdminAboutApplication(user);
    }

    public void recordLogin(String username) {
        AppUser user = userRepository.findByUsername(username).
                orElseThrow(UserNotFoundException::new);

        userRepository.save(user.toBuilder().
                lastLoginAt(Instant.now()).build());
    }

    public void activate(ActivateCodeRequestDto activateCodeRequestDto) {
        AppUser user = userRepository.findByUsername(activateCodeRequestDto.username()).
                orElseThrow(() -> new BadCredentialsException("Benutzername oder Passwort falsch"));

        int attempts = Objects.requireNonNullElse(user.activationAttempts(), 0);

        if (!passwordEncoder.matches(activateCodeRequestDto.password(), user.password())) {
            throw new BadCredentialsException("Benutzername oder Passwort falsch");
        }

        if (user.accountStatus() != AccountStatus.PENDING) {
            throw new ApplicationNotPendingException();
        }

        if (attempts >= AppUser.MAX_ACTIVATION_ATTEMPTS) {
            throw new ActivationLockedException();
        }

        if (user.activationCode() == null ||
                user.activationCodeExpiresAt().isBefore(Instant.now())) {
            throw new NoValidActivationCodeException();
        }

        if (!passwordEncoder.matches(activateCodeRequestDto.activationCode(),
                user.activationCode())) {
            int failedAttempts = attempts + 1;

            userRepository.save(user.toBuilder()
                    .activationAttempts(failedAttempts)
                    .activationCode(failedAttempts >= AppUser.MAX_ACTIVATION_ATTEMPTS ?
                            null : user.activationCode())
                    .build());

            throw new InvalidActivationCodeException();
        }

        userRepository.save(user.toBuilder()
                .accountStatus(AccountStatus.ACTIVE)
                .verificationStatus(VerificationStatus.VERIFIED)
                .activationCode(null)
                .activationCodeExpiresAt(null)
                .build());
    }

    public void changePassword(String username, ChangePasswordRequestDto dto) {
        AppUser user = userRepository.findByUsername(username).
                orElseThrow(UserNotFoundException::new);

        if (user.role() == Role.ADMIN) {
            throw new AdminPasswordChangeNotAllowedException();
        }

        if (!passwordEncoder.matches(dto.currentPassword(), user.password())) {
            throw new WrongPasswordException();
        }

        if (passwordEncoder.matches(dto.newPassword(), user.password())) {
            throw new SamePasswordException();
        }

        AppUser.AppUserBuilder builder = user.toBuilder()
                .password(passwordEncoder.encode(dto.newPassword()));

        if (user.role() == Role.AUTHORITY) {
            builder.mustChangePassword(false);
        }

        userRepository.save(builder.build());

        mailService.sendPasswordChangedInfo(user);
    }

    public void requestPasswordReset(ForgotPasswordRequestDto dto) {
        AppUser user = userRepository.findByEmail(dto.email()).
                orElse(null);

        if (user == null
                || user.role() == Role.ADMIN
                || user.accountStatus() == AccountStatus.LOCKED) {
            return;
        }

        if (user.passwordResetExpiresAt() != null
                && user.passwordResetExpiresAt().isAfter(Instant.now().plus(14, ChronoUnit.MINUTES))) {
            return;
        }

        String code = CodeGenerator.generateCode();

        userRepository.save(user.toBuilder()
                .passwordResetCode(passwordEncoder.encode(code))
                .passwordResetAttempts(0)
                .passwordResetExpiresAt(Instant.now().plus(15, ChronoUnit.MINUTES))
                .build());

        mailService.sendPasswordResetCode(user, code);
    }

    public void resetPassword(ResetPasswordRequestDto dto) {
        AppUser user = userRepository.findByEmail(dto.email())
                .orElseThrow(InvalidResetCodeException::new);

        int attempts = Objects.requireNonNullElse(user.passwordResetAttempts(), 0);

        if (user.role() == Role.ADMIN
                || user.accountStatus() == AccountStatus.LOCKED) {
            throw new InvalidResetCodeException();
        }

        if (user.passwordResetCode() == null
                || user.passwordResetExpiresAt().isBefore(Instant.now())) {
            throw new InvalidResetCodeException();
        }

        if (!passwordEncoder.matches(dto.code(), user.passwordResetCode())) {
            int failedAttempts = attempts + 1;

            userRepository.save(user.toBuilder()
                    .passwordResetAttempts(failedAttempts)
                    .passwordResetCode(failedAttempts >= AppUser.MAX_ACTIVATION_ATTEMPTS ?
                            null : user.passwordResetCode())
                    .build());

            throw new InvalidResetCodeException();
        }

        if (passwordEncoder.matches(dto.newPassword(), user.password())) {
            throw new SamePasswordException();
        }

        userRepository.save(user.toBuilder()
                .password(passwordEncoder.encode(dto.newPassword()))
                .passwordResetCode(null)
                .passwordResetAttempts(null)
                .passwordResetExpiresAt(null)
                .mustChangePassword(user.role() == Role.AUTHORITY
                        ? Boolean.FALSE : user.mustChangePassword())
                .build());

        mailService.sendPasswordChangedInfo(user);
    }
}
