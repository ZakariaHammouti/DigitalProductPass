package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class InvalidActivationCodeException extends ApiException {

    public InvalidActivationCodeException() {
        super(HttpStatus.BAD_REQUEST, "Aktivierungscode falsch");
    }
}
