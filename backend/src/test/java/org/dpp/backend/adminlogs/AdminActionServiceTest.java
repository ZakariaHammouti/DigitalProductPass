package org.dpp.backend.adminlogs;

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

    private final AdminActionRepository adminActionRepository = mock(AdminActionRepository.class);
    private final AdminActionService adminActionService = new AdminActionService(adminActionRepository);

    @Test
    void recordAction_savesTypeDateAndTargetAccount() {
        AppUser target = AppUser.builder().id("1").username("firma").company("Test GmbH").build();

        adminActionService.recordAction(AdminActionType.LOCK_USER, target);

        ArgumentCaptor<AdminAction> captor = ArgumentCaptor.forClass(AdminAction.class);
        verify(adminActionRepository).save(captor.capture());
        AdminAction saved = captor.getValue();
        assertThat(saved.id()).isNotNull();
        assertThat(saved.type()).isEqualTo(AdminActionType.LOCK_USER);
        assertThat(saved.createdAt()).isCloseTo(Instant.now(), within(1, ChronoUnit.MINUTES));
        assertThat(saved.targetUserId()).isEqualTo("1");
        assertThat(saved.targetUsername()).isEqualTo("firma");
        assertThat(saved.targetCompany()).isEqualTo("Test GmbH");
    }

    @Test
    void getActions_returnsActionsNewestFirst() {
        AdminAction newer = new AdminAction("2", AdminActionType.UNLOCK_USER,
                Instant.parse("2026-12-22T10:00:00Z"), "1", "firma", "Test GmbH");
        AdminAction older = new AdminAction("1", AdminActionType.LOCK_USER,
                Instant.parse("2026-12-21T10:00:00Z"), "1", "firma", "Test GmbH");
        when(adminActionRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(newer, older));

        assertThat(adminActionService.getActions()).containsExactly(newer, older);
    }
}
