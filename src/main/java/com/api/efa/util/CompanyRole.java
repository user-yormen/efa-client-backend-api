package com.api.efa.util;

/**
 * Defines the roles that a user can have within a company.
 */
public enum CompanyRole {
    /**
     * Company administrator with full access to all company resources and settings.
     * Can manage users, instruments, and view all data.
     */
    COMPANY_ADMIN,

    COMPANY_USER,

    /**
     * Manager with access to manage instruments and view company data.
     * Can create, update, and manage investment instruments.
     */
    COMPANY_MANAGER,
    
    /**
     * Analyst with read-only access to company data.
     * Can view instruments and generate reports but cannot make changes.
     */
    ANALYST,
    
    /**
     * Support staff with limited access to customer service functions.
     * Can view basic company information and assist with customer inquiries.
     */
    COMPANY_CUSTOMER_SUPPORT
}
