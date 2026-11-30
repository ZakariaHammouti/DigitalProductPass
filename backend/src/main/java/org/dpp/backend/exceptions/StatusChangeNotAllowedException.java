package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class StatusChangeNotAllowedException extends ApiException {
    public StatusChangeNotAllowedException() {
        super(HttpStatus.CONFLICT, "Statuswechsel nicht möglich");
    }
}
