package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class ProductTypeNotFoundException extends ApiException {
    public ProductTypeNotFoundException() {
        super(HttpStatus.NOT_FOUND,
                "Produkttyp nicht gefunden");
    }
}
