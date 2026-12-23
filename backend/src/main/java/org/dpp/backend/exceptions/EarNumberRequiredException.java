package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class EarNumberRequiredException extends ApiException {

    public EarNumberRequiredException() {
        super(HttpStatus.BAD_REQUEST, "EAR-Nummer ist für Hersteller Pflicht");
    }
}
