package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class UserNotFoundException extends ApiException {

    public UserNotFoundException() {
        super(HttpStatus.NOT_FOUND,
                "Benutzer nicht gefunden");
    }
}
