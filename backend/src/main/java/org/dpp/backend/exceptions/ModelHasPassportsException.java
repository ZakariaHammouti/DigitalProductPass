package org.dpp.backend.exceptions;

import org.springframework.http.HttpStatus;

public class ModelHasPassportsException extends ApiException {

    public ModelHasPassportsException() {
        super(HttpStatus.CONFLICT,
                "Modell kann nicht gelöscht werden, weil es Pässe dazu gibt");
    }
}
