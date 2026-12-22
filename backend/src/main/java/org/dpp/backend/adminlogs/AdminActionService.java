package org.dpp.backend.adminlogs;


import org.dpp.backend.user.AppUser;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class AdminActionService {

    private final AdminActionRepository adminActionRepository;

    public AdminActionService(AdminActionRepository adminActionRepository) {
        this.adminActionRepository = adminActionRepository;
    }

    public void recordAction(AdminActionType type, AppUser target) {
        Instant now = Instant.now();

        AdminAction adminAction = new AdminAction(
                UUID.randomUUID().toString(),
                type,
                now,
                target.id(),
                target.username(),
                target.company()
        );

        adminActionRepository.save(adminAction);
    }

    public List<AdminAction> getActions() {

        return adminActionRepository.findAllByOrderByCreatedAtDesc();
    }
}
