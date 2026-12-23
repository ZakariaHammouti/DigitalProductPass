package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class NoValidActivationCodeException extends ApiException {

    public NoValidActivationCodeException() {
        super(HttpStatus.BAD_REQUEST, "Kein gültiger Aktivierungscode – bitte beim Admin melden");
    }
}
