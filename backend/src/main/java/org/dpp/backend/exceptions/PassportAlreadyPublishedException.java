package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class PassportAlreadyPublishedException extends ApiException {

    public PassportAlreadyPublishedException() {
        super(HttpStatus.CONFLICT,
                "Pass wurde bereits veröffentlicht");
    }
}
