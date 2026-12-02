package com.grioteproject.platform.shared.exception;

/** The caller did the same thing too often; the message says how long to wait. */
public class TooManyRequestsException extends AppException {

    public TooManyRequestsException(String message) {
        super(message, ErrorCode.TOO_MANY_REQUESTS);
    }
}
