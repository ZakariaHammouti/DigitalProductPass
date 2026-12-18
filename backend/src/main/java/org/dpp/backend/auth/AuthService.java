package org.dpp.backend.auth;

import org.dpp.backend.exceptions.EmailAlreadyExistsException;
import org.dpp.backend.exceptions.RoleNotAllowedException;
import org.dpp.backend.exceptions.UserNotFoundException;
import org.dpp.backend.exceptions.UsernameAlreadyExistsException;
import org.dpp.backend.user.UserRepository;
import org.dpp.backend.user.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void register(RegisterRequestDto registerRequestDto) {

        if (registerRequestDto.role() != Role.MANUFACTURER
                && registerRequestDto.role() != Role.RECYCLER) {
            throw new RoleNotAllowedException();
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
                .build();

        userRepository.save(user);
    }

    public void recordLogin(String username) {
        AppUser user = userRepository.findByUsername(username).
                orElseThrow(UserNotFoundException::new);

        userRepository.save(user.toBuilder().
                lastLoginAt(Instant.now()).build());
    }
}
