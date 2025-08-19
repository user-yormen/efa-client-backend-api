package com.api.efa.dto.user;

import com.api.efa.util.KycStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO representing user KYC information for investment requests.
 */
@Data
@Builder
public class UserKycDto {
    private UUID id;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String country;
    private String postalCode;
    private String idType;  // e.g., "PASSPORT", "DRIVING_LICENSE", "NATIONAL_ID"
    private String idNumber;
    private LocalDate idExpiryDate;
    private KycStatus kycStatus;
    private String kycVerificationId;
    private String taxId;
    private String nationality;
    private String occupation;
    private String employerName;
    private String annualIncomeRange;
    private String sourceOfFunds;
}
