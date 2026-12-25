package org.dpp.backend.passportview;

import org.dpp.backend.passport.HistoryEvent;
import org.dpp.backend.passport.PassportStatus;

import java.util.List;

public record PassportViewDto(
        String id,
        String serialNumber,
        String modelName,
        String manufacturerCompany,
        PassportStatus status,
        List<ViewField> fields,
        List<HistoryEvent> history,
        String predecessorId,
        String newUsage,
        String successorId,
        String productType,
        boolean hasImage
) {
}
