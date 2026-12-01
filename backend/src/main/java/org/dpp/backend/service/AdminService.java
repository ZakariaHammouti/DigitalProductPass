package org.dpp.backend.service;

import org.dpp.backend.admin.ApplicationResponseDto;
import org.dpp.backend.admin.UserResponseDto;
import org.dpp.backend.exceptions.AdminNotLockableException;
import org.dpp.backend.exceptions.ApplicationNotPendingException;
import org.dpp.backend.exceptions.StatusChangeNotAllowedException;
import org.dpp.backend.exceptions.UserNotFoundException;
import org.dpp.backend.repository.UserRepository;
import org.dpp.backend.user.AccountStatus;
import org.dpp.backend.user.AppUser;
import org.dpp.backend.user.Role;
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
}
