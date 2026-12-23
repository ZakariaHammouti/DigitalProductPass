package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class ProductModelNotFoundException extends ApiException {

    public ProductModelNotFoundException() {
        super(HttpStatus.NOT_FOUND,
                "Produktmodell nicht gefunden");
    }
}
