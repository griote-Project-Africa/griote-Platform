package com.grioteproject.platform.shared.exception;

public class ForbiddenException extends AppException {

    public ForbiddenException(String message) {
        super(message, ErrorCode.FORBIDDEN);
    }
}
