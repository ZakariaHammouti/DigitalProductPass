package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class InvalidResetCodeException extends ApiException {

    public InvalidResetCodeException() {
        super(HttpStatus.BAD_REQUEST, "Code ist falsch oder abgelaufen");
    }
}
