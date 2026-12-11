package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class ModelNameAlreadyExistsException extends ApiException {

    public ModelNameAlreadyExistsException() {
        super(HttpStatus.CONFLICT, "Es gibt bereits ein Modell mit diesem Namen");
    }
}

