package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class InvalidCsvException extends ApiException {

    public InvalidCsvException() {
        super(HttpStatus.BAD_REQUEST,
                "Datei ist keine lesbare CSV-Datei");
    }
}
