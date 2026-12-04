package org.dpp.backend.exceptions;

import java.util.List;
import java.util.Map;

public class InvalidFieldValuesException extends RuntimeException {

    private final Map<String, List<String>> errors;

    public InvalidFieldValuesException(String message, Map<String, List<String>> errors) {
        super(message);
        this.errors = errors;
    }

    public Map<String, List<String>> getErrors() {
        return errors;
    }
}
