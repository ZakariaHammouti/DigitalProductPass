package org.dpp.backend.service;

import org.dpp.backend.admin.ApplicationResponseDto;
import org.dpp.backend.admin.CreateAuthorityRequestDto;
import org.dpp.backend.admin.UserResponseDto;
import org.dpp.backend.exceptions.*;
import org.dpp.backend.repository.UserRepository;
import org.dpp.backend.user.AccountStatus;
import org.dpp.backend.user.AppUser;
import org.dpp.backend.user.Role;
import org.dpp.backend.user.VerificationStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(UserRepository userRepository,
                        PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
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
                        user.createdAt()
                )).toList();
    }

    public void approve(String id) {
        changePendingStatus(id, AccountStatus.ACTIVE);
    }

    public void reject(String id) {
        changePendingStatus(id, AccountStatus.REJECTED);
    }

    private void changePendingStatus(String id, AccountStatus status) {
        AppUser user = userRepository.findById(id).
                orElseThrow(() -> new UserNotFoundException());

        if (user.accountStatus() != AccountStatus.PENDING) {
            throw new ApplicationNotPendingException();
        }

        userRepository.save(user.toBuilder()
                .accountStatus(status)
                .build());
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
                        user.verificationStatus()
                )).toList();
    }

    private void changeStatus(String id, AccountStatus fromStatus,
                              AccountStatus toStatus) {
        AppUser user = userRepository.findById(id).
                orElseThrow(() -> new UserNotFoundException());

        //Verhindern dass ein Admin gesperrt wird
        if (toStatus == AccountStatus.LOCKED && user.role() == Role.ADMIN) {
            throw new AdminNotLockableException();
        }

        if (user.accountStatus() != fromStatus) {
            throw new StatusChangeNotAllowedException();
        }

        userRepository.save(user.toBuilder()
                .accountStatus(toStatus)
                .build());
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
                .verificationStatus(VerificationStatus.UNVERIFIED)
                .createdAt(Instant.now())
                .build();

        userRepository.save(user);
    }
}
