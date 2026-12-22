package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class AdminPasswordChangeNotAllowedException extends ApiException {
    public AdminPasswordChangeNotAllowedException() {
        super(HttpStatus.FORBIDDEN,
                "Das Admin-Passwort wird über die Umgebungsvariable verwaltet");
    }
}
