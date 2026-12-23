package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class WrongPasswordException extends ApiException {

    public WrongPasswordException() {
        super(HttpStatus.BAD_REQUEST, "Aktuelles Passwort ist falsch");
    }
}
