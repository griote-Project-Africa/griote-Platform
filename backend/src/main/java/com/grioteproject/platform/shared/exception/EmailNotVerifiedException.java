package com.grioteproject.platform.shared.exception;

/** Signing in is refused until the address is confirmed; the client branches on the code. */
public class EmailNotVerifiedException extends AppException {

    public EmailNotVerifiedException(String message) {
        super(message, ErrorCode.EMAIL_NOT_VERIFIED);
    }
}
