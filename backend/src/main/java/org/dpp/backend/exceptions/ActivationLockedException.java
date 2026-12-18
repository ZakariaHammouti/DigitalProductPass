package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class ActivationLockedException extends ApiException {

    public ActivationLockedException() {
        super(HttpStatus.CONFLICT,
                "Zu viele Fehlversuche – bitte beim Admin melden");
    }
}
