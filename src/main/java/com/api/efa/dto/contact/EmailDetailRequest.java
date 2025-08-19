package com.api.efa.dto.contact;

import com.api.efa.util.ContactType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailDetailRequest {
    private String id;
    private String email;
    private boolean isDefaultEmail;
    private String emailDetailVerificationStatus;
    private ContactType emailContactType;
    private UUID userProfileId;
    private UUID businessProfileId;
    private String verificationCode;
    private String verificationReference;
}
