package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class ImageNotFoundException extends ApiException {
    public ImageNotFoundException() {
        super(HttpStatus.NOT_FOUND,
                "Bild nicht gefunden");
    }
}
