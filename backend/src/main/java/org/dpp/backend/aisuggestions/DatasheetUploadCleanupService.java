package org.dpp.backend.aisuggestions;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class DatasheetUploadCleanupService {

    private final DatasheetUploadRepository datasheetUploadRepository;

    public DatasheetUploadCleanupService(DatasheetUploadRepository datasheetUploadRepository) {
        this.datasheetUploadRepository = datasheetUploadRepository;
    }

    @Scheduled(cron = "0 0 * * * *")
    public void deleteOrphanedUploads() {
        datasheetUploadRepository.deleteByModelIdIsNullAndCreatedAtBefore(Instant.now().minus(24, ChronoUnit.HOURS));
    }
}
