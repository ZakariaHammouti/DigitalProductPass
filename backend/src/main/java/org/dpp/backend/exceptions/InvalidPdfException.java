package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class InvalidPdfException extends ApiException {

    public InvalidPdfException() {
        super(HttpStatus.BAD_REQUEST, "Datei ist kein lesbares PDF");
    }
}
