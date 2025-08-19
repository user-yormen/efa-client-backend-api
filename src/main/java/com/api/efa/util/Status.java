package com.api.efa.util;

public enum Status {
    PENDING,        // Initial state, not yet attempted
    SUCCESS,        // Successfully delivered
    FAILED,         // Failed after max attempts
    RETRY_SCHEDULED, // Will be retried
    DELIVERED
}
