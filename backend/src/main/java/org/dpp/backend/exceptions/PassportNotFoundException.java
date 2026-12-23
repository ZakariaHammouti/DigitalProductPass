package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class PassportNotFoundException extends ApiException {
    public PassportNotFoundException() {
        super(HttpStatus.NOT_FOUND,
                "Pass nicht gefunden");
    }
}
