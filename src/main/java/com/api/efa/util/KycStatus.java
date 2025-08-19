package com.api.efa.util;

public enum KycStatus {
    VERIFIED,   // KYC verification completed
    NOT_SUBMITTED,

    PENDING,    // KYC verification in progress
    REJECTED,   // KYC verification failed
    UNVERIFIED,  // KYC not started
    APPROVED
}
