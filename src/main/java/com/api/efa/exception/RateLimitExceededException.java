package com.api.efa.exception;

import lombok.Getter;

@Getter
public class RateLimitExceededException extends RuntimeException {
    private final long waitTimeMillis;

    public RateLimitExceededException(String message, long waitTimeMillis) {
        super(message);
        this.waitTimeMillis = waitTimeMillis;
    }

}
