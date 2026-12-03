package com.ruipatinha.youthfootball.exception;

/** Thrown when a request would create a duplicate. Mapped to HTTP 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
