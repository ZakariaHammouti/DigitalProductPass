package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class InvalidImageException extends ApiException {

    public InvalidImageException() {
        super(HttpStatus.BAD_REQUEST, "Nur JPG oder PNG bis 2 MB erlaubt");
    }
}
