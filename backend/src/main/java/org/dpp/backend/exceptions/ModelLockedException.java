package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class ModelLockedException extends ApiException {

    public ModelLockedException() {
        super(HttpStatus.CONFLICT,
                "Modellbearbeitung nach Veröffentlichung der Pässe nicht möglich. " +
                        "Bitte erstelle ein neues Modell.");
    }
}
