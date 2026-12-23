package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class PassportNotPublishedException extends ApiException {

    public PassportNotPublishedException() {
        super(HttpStatus.CONFLICT,
                "Pass ist noch nicht veröffentlicht");
    }
}
