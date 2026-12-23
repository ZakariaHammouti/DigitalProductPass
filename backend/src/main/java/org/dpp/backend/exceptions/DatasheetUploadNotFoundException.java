package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class DatasheetUploadNotFoundException extends ApiException {
    public DatasheetUploadNotFoundException() {
        super(HttpStatus.NOT_FOUND,
                "Datenblatt nicht gefunden");
    }
}
