package org.dpp.backend.adminlogs;

import jakarta.transaction.Transactional;
import org.dpp.backend.adminlogs.postgres.AdminActionEntity;
import org.dpp.backend.adminlogs.postgres.AdminActionEntityRepository;
import org.dpp.backend.adminlogs.postgres.TargetUser;
import org.dpp.backend.adminlogs.postgres.TargetUserRepository;
import org.dpp.backend.user.AppUser;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class AdminActionService {

    private final AdminActionEntityRepository adminActionRepository;
    private final TargetUserRepository targetUserRepository;

    public AdminActionService(AdminActionEntityRepository adminActionRepository, TargetUserRepository targetUserRepository) {
        this.adminActionRepository = adminActionRepository;
        this.targetUserRepository = targetUserRepository;
    }

    @Transactional
    public void recordAction(AdminActionType type, AppUser target) {
        Instant now = Instant.now();

        TargetUser targetUser = new TargetUser(
                target.id(),
                target.username(),
                target.company()
        );

        AdminActionEntity adminActionEntity = new AdminActionEntity(
                UUID.randomUUID().toString(),
                type,
                now,
                targetUser
        );

        targetUserRepository.save(targetUser);
        adminActionRepository.save(adminActionEntity);
    }

    public List<AdminAction> getActions() {
        return adminActionRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(action -> new AdminAction(
                        action.getId(),
                        action.getType(),
                        action.getCreatedAt(),
                        action.getTargetUser().getId(),
                        action.getTargetUser().getUsername(),
                        action.getTargetUser().getCompany()
                ))
                .toList();
    }
}
