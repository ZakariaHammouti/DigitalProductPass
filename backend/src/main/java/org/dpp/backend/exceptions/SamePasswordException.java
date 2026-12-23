package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class SamePasswordException extends ApiException {

    public SamePasswordException() {
        super(HttpStatus.BAD_REQUEST, "Neues Passwort muss sich vom alten unterscheiden");
    }
}
