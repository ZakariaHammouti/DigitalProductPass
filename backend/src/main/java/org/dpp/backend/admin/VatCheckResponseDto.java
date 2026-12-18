package org.dpp.backend.admin;

import org.dpp.backend.vies.VatCheckStatus;

public record VatCheckResponseDto(
        VatCheckStatus status) {
}
