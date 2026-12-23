package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class UsernameAlreadyExistsException extends ApiException {

    public UsernameAlreadyExistsException() {

        super(HttpStatus.CONFLICT, "Dieser Benutzername ist bereits vergeben");
    }
}
