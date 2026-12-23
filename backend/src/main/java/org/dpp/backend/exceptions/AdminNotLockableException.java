package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class AdminNotLockableException extends ApiException {
    public AdminNotLockableException() {
        super(HttpStatus.CONFLICT, "Ein Admin kann nicht gesperrt werden");
    }
}
