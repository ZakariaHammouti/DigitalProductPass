package org.dpp.backend.admin;

import org.dpp.backend.adminlogs.AdminActionService;
import org.dpp.backend.adminlogs.AdminActionType;
import org.dpp.backend.exceptions.*;
import org.dpp.backend.user.UserRepository;
import org.dpp.backend.user.AccountStatus;
import org.dpp.backend.user.AppUser;
import org.dpp.backend.user.Role;
import org.dpp.backend.user.VerificationStatus;
import org.dpp.backend.vies.VatCheckStatus;
import org.dpp.backend.vies.ViesClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final ViesClient viesClient;
    private final PasswordEncoder passwordEncoder;
    private final AdminActionService adminActionService;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String CODE_CHARACTERS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final int CODE_LENGTH = 8;

    public AdminService(UserRepository userRepository,
                        PasswordEncoder passwordEncoder,
                        ViesClient viesClient,
                        AdminActionService adminActionService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.viesClient = viesClient;
        this.adminActionService = adminActionService;
    }

    public List<ApplicationResponseDto> getPendingApplications() {
        return userRepository.findByAccountStatus(AccountStatus.PENDING).
                stream().map(user -> new ApplicationResponseDto(
                        user.id(),
                        user.username(),
                        user.email(),
                        user.company(),
                        user.role(),
                        user.verificationStatus(),
                        user.createdAt(),
                        user.vatId(),
                        user.commercialRegisterNumber(),
                        user.registerCourt(),
                        user.earNumber(),
                        user.activationCodeExpiresAt(),
                        Objects.requireNonNullElse(user.activationAttempts(), 0)
                )).toList();
    }

    public void reject(String id) {
        AppUser user = userRepository.findById(id).
                orElseThrow(UserNotFoundException::new);

        if (user.accountStatus() != AccountStatus.PENDING) {
            throw new ApplicationNotPendingException();
        }

        userRepository.delete(user);

        adminActionService.recordAction(AdminActionType.REJECT,
                user);
    }

    public List<UserResponseDto> getAllUsers() {
        List<AppUser> listAllUsers = userRepository.findAll();

        return listAllUsers.stream()
                .map(user -> new UserResponseDto(
                        user.id(),
                        user.username(),
                        user.role(),
                        user.accountStatus(),
                        user.email(),
                        user.company(),
                        user.verificationStatus(),
                        user.lastLoginAt()
                )).toList();
    }

    private void changeStatus(String id, AccountStatus fromStatus,
                              AccountStatus toStatus) {
        AppUser user = userRepository.findById(id).
                orElseThrow(UserNotFoundException::new);

        if (toStatus == AccountStatus.LOCKED && user.role() == Role.ADMIN) {
            throw new AdminNotLockableException();
        }

        if (user.accountStatus() != fromStatus) {
            throw new StatusChangeNotAllowedException();
        }

        userRepository.save(user.toBuilder()
                .accountStatus(toStatus)
                .build());

        AdminActionType adminActionType = toStatus == AccountStatus.LOCKED
                ? AdminActionType.LOCK_USER
                : AdminActionType.UNLOCK_USER;

        adminActionService.recordAction(adminActionType, user);
    }

    public void lockUser(String id) {
        changeStatus(id, AccountStatus.ACTIVE, AccountStatus.LOCKED);
    }

    public void unlockUser(String id) {
        changeStatus(id, AccountStatus.LOCKED, AccountStatus.ACTIVE);
    }

    public void createAuthority(CreateAuthorityRequestDto authorityRequestDto) {

        if (userRepository.existsByUsername(authorityRequestDto.username())) {
            throw new UsernameAlreadyExistsException();
        }
        if (userRepository.existsByEmail(authorityRequestDto.email())) {
            throw new EmailAlreadyExistsException();
        }

        AppUser user = AppUser.builder()
                .id(UUID.randomUUID().toString())
                .username(authorityRequestDto.username())
                .email(authorityRequestDto.email())
                .password(passwordEncoder.encode(authorityRequestDto.password()))
                .role(Role.AUTHORITY)
                .accountStatus(AccountStatus.ACTIVE)
                .company(authorityRequestDto.company())
                .verificationStatus(VerificationStatus.VERIFIED)
                .createdAt(Instant.now())
                .mustChangePassword(true)
                .build();

        userRepository.save(user);

        adminActionService.recordAction(AdminActionType.CREATE_AUTHORITY,
                user);
    }

    public String createActivationCode(String id) {
        AppUser user = userRepository.findById(id).
                orElseThrow(UserNotFoundException::new);

        if (user.accountStatus() != AccountStatus.PENDING) {
            throw new ApplicationNotPendingException();
        }

        String activationCode = generateCode();

        userRepository.save(user.toBuilder()
                .activationCode(passwordEncoder.encode(activationCode)).
                activationAttempts(0)
                .activationCodeExpiresAt(Instant.now().plus(10, ChronoUnit.DAYS))
                .build());

        adminActionService.recordAction(AdminActionType.CREATE_ACTIVATION_CODE, user);

        return activationCode;
    }

    private String generateCode() {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(CODE_CHARACTERS.charAt(RANDOM.nextInt(CODE_CHARACTERS.length())));
        }
        return code.toString();
    }

    public VatCheckStatus checkVatId(String id) {
        AppUser user = userRepository.findById(id).
                orElseThrow(UserNotFoundException::new);
        return viesClient.check(user.vatId());
    }
}
