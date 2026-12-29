package org.dpp.backend.adminlogs;

import org.dpp.backend.adminlogs.postgres.AdminActionEntity;
import org.dpp.backend.adminlogs.postgres.AdminActionEntityRepository;
import org.dpp.backend.adminlogs.postgres.TargetUser;
import org.dpp.backend.adminlogs.postgres.TargetUserRepository;
import org.dpp.backend.user.AppUser;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.Mockito.*;

class AdminActionServiceTest {

    private final AdminActionEntityRepository adminActionRepository = mock(AdminActionEntityRepository.class);
    private final TargetUserRepository targetUserRepository = mock(TargetUserRepository.class);
    private final AdminActionService adminActionService = new AdminActionService(adminActionRepository,
            targetUserRepository);

    @Test
    void recordAction_savesTypeDateAndTargetAccount() {
        AppUser target = AppUser.builder().id("1").username("firma").company("Test GmbH").build();

        adminActionService.recordAction(AdminActionType.LOCK_USER, target);

        ArgumentCaptor<AdminActionEntity> captor = ArgumentCaptor.forClass(AdminActionEntity.class);
        verify(adminActionRepository).save(captor.capture());
        AdminActionEntity saved = captor.getValue();
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getType()).isEqualTo(AdminActionType.LOCK_USER);
        assertThat(saved.getCreatedAt()).isCloseTo(Instant.now(), within(1, ChronoUnit.MINUTES));
        assertThat(saved.getTargetUser().getId()).isEqualTo("1");
        assertThat(saved.getTargetUser().getUsername()).isEqualTo("firma");
        assertThat(saved.getTargetUser().getCompany()).isEqualTo("Test GmbH");
    }

    @Test
    void getActions_returnsActionsNewestFirst() {
        TargetUser targetUser = new TargetUser("1", "firma", "Test GmbH");
        AdminActionEntity newer = new AdminActionEntity("2", AdminActionType.UNLOCK_USER,
                Instant.parse("2026-12-22T10:00:00Z"), targetUser);
        AdminActionEntity older = new AdminActionEntity("1", AdminActionType.LOCK_USER,
                Instant.parse("2026-12-21T10:00:00Z"), targetUser);

        when(adminActionRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(newer, older));

        assertThat(adminActionService.getActions()).containsExactly(
                new AdminAction("2", AdminActionType.UNLOCK_USER,
                        Instant.parse("2026-12-22T10:00:00Z"), "1", "firma", "Test GmbH"),
                new AdminAction("1", AdminActionType.LOCK_USER,
                        Instant.parse("2026-12-21T10:00:00Z"), "1", "firma", "Test GmbH"));
    }
}
