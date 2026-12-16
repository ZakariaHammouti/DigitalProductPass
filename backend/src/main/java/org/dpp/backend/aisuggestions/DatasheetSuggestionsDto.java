package org.dpp.backend.aisuggestions;

import java.util.Map;

public record DatasheetSuggestionsDto(
        String uploadId,
        Map<String, Object> suggestions,
        String message) {
}
