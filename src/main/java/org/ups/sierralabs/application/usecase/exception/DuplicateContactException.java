package org.ups.sierralabs.application.usecase.exception;

public class DuplicateContactException extends RuntimeException {

    private final String field;

    public DuplicateContactException(String field) {
        super("A contact with this " + field + " already exists");
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
