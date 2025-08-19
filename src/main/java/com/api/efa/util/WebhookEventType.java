package com.api.efa.util;

public enum WebhookEventType {
    // Company events
    COMPANY_VERIFIED,
    COMPANY_SUSPENDED,

    // Instrument events
    INSTRUMENT_CREATED,
    INSTRUMENT_UPDATED,
    INSTRUMENT_DEACTIVATED,

    // Investment events
    INVESTMENT_REQUEST_CREATED,
    INVESTMENT_REQUEST_APPROVED,
    INVESTMENT_REQUEST_REJECTED,
    INVESTMENT_COMPLETED,

    // KYC events
    KYC_VERIFIED,
    KYC_PENDING,
    KYC_REJECTED,

    // System events
    SYSTEM_MAINTENANCE,
    SYSTEM_UPDATE,

    INVESTMENT_CREATED,
    INVESTMENT_UPDATED,
    INVESTMENT_DELETED,

    // Company related events
    COMPANY_CREATED,
    COMPANY_UPDATED,
    // User related events
    USER_REGISTERED,
    USER_VERIFIED,
    USER_UPDATED,

    // Transaction related events
    TRANSACTION_CREATED,
    TRANSACTION_COMPLETED,
    TRANSACTION_FAILED,

    // System events
    SYSTEM_UPGRADE,

    // Custom events
    CUSTOM_EVENT;

    /**
     * Check if the event type is valid.
     *
     * @param eventType the event type to check
     * @return true if the event type is valid, false otherwise
     */
    public static boolean isValid(String eventType) {
        if (eventType == null) {
            return false;
        }
        try {
            com.api.efa.util.WebhookEventType.valueOf(eventType.toUpperCase());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
