package com.api.efa.dto.contact;

import com.api.efa.util.ContactType;
import com.api.efa.util.VerificationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PhoneNumberResponse {

    private UUID id;
    private String phoneNumber;
    private String zipCode;
    private String countryCode;

    private boolean isDefaultPhoneNumber;

    private ContactType phoneNumberContactType;

    private VerificationStatus phoneNumberVerificationStatus;

    private String phoneNumberVerificationStatusRemarks;

    private UUID phoneNumberUserProfile;

    private String verificationReference;

    private String verificationCode;

    Timestamp verifiedCodeExpiry;

    Timestamp createdAt;

    Timestamp updatedAt;
}
