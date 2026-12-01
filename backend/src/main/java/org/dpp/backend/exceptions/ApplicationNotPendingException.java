package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class ApplicationNotPendingException extends ApiException {

    public ApplicationNotPendingException() {
        super(HttpStatus.CONFLICT,
                "Antrag wurde bereits bearbeitet");
    }
}
