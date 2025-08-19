package com.api.efa.util;

public enum InvestmentStatus {
    PENDING,    // Initial state
    UNDER_REVIEW,
    APPROVED,   // Company approved the request
    REJECTED,   // Company rejected the request
    COMPLETED,  // Investment successfully processed
    CANCELLED   // User cancelled the request
}
