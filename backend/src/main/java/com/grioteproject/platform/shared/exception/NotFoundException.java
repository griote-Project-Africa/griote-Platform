package com.grioteproject.platform.shared.exception;

public class NotFoundException extends AppException {

    public NotFoundException(String message) {
        super(message, ErrorCode.NOT_FOUND);
    }

    /** "Depot introuvable (id = 12)." — enough to debug, nothing internal leaked. */
    public NotFoundException(String what, String field, Object value) {
        this(what + " introuvable (" + field + " = " + value + ").");
    }
}
