package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class RoleNotAllowedException extends ApiException {

    public RoleNotAllowedException() {
        super(HttpStatus.BAD_REQUEST, "Registrierung nur als Hersteller, Recycler oder Aufbereiter/Umnutzer möglich");
    }
}
