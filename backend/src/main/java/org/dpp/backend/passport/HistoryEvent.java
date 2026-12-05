package org.dpp.backend.passport;

import java.time.Instant;

public record HistoryEvent(
        HistoryEventType type,
        Instant timestamp,
        String actor) {
}
