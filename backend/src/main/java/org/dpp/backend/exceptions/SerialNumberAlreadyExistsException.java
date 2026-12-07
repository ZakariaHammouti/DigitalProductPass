package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class SerialNumberAlreadyExistsException extends ApiException {

    public SerialNumberAlreadyExistsException() {
        super(HttpStatus.CONFLICT, "Diese Seriennummer gibt es für dieses Modell bereits");
    }
}

