package org.dpp.backend.aisuggestions;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class DatasheetUploadCleanupServiceTest {

    private final DatasheetUploadRepository datasheetUploadRepository = mock(DatasheetUploadRepository.class);
    private final DatasheetUploadCleanupService cleanupService =
            new DatasheetUploadCleanupService(datasheetUploadRepository);

    @Test
    void deleteOrphanedUploads_deletesUploadsOlderThan24Hours() {
        Instant before = Instant.now();
        cleanupService.deleteOrphanedUploads();
        Instant after = Instant.now();

        ArgumentCaptor<Instant> captor = ArgumentCaptor.forClass(Instant.class);
        verify(datasheetUploadRepository).deleteByModelIdIsNullAndCreatedAtBefore(captor.capture());

        assertThat(captor.getValue()).isBetween(
                before.minus(24, ChronoUnit.HOURS),
                after.minus(24, ChronoUnit.HOURS));
    }
}
