package com.creditcard.origination.exception;

import org.springframework.http.HttpStatus;

public class InvalidActivationException extends RuntimeException {

    private final HttpStatus status;

    public InvalidActivationException(String message) {
        this(message, HttpStatus.BAD_REQUEST);
    }

    public InvalidActivationException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
