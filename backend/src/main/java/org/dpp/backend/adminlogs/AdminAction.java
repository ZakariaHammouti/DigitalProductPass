package org.dpp.backend.adminlogs;

import java.time.Instant;

public record AdminAction(
        String id,
        AdminActionType type,
        Instant createdAt,
        String targetUserId,
        String targetUsername,
        String targetCompany
) {
}
