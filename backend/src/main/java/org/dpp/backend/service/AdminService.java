package org.dpp.backend.service;

import org.dpp.backend.admin.ApplicationResponseDto;
import org.dpp.backend.repository.UserRepository;
import org.dpp.backend.user.AccountStatus;
import org.dpp.backend.user.AppUser;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;

    public AdminService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<ApplicationResponseDto> getPendingApplications() {
        return userRepository.findByAccountStatus(AccountStatus.PENDING).
                stream().map(user -> new ApplicationResponseDto(
                        user.id(),
                        user.username(),
                        user.company(),
                        user.role(),
                        user.verificationStatus(),
                        user.createdAt()
                )).toList();
    }
}
