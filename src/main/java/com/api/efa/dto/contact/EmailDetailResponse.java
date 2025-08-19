package com.api.efa.dto.contact;

import com.api.efa.util.ContactType;
import com.api.efa.util.VerificationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

//@Data
//@Builder
//@NoArgsConstructor
//@AllArgsConstructor
//public class EmailDetailResponse {
//    private String id;
//
//    private String email;
//
//    private boolean isDefaultEmail;
//
//    private ContactType emailContactType;
//
//    private UUID emailUserProfileId;
//
//    private UUID emailBusinessProfileId;
//
//    @Enumerated(EnumType.STRING)
//    private VerificationStatus emailDetailVerificationStatus;
//    private String emailDetailVerificationStatusRemarks;
//}


// Response DTO - for outgoing responses
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailDetailResponse {
    private String id;
    @NotNull
    private String email;
    private boolean isDefaultEmail;
    @NotNull
    private ContactType emailContactType;
    private VerificationStatus emailDetailVerificationStatus;
    private String emailDetailVerificationStatusRemarks;

    // Nested DTOs for parent references (without circular references)
    private UUID userProfileId;
    private UUID businessProfileId;

    private String verificationReference;
    private String verificationCode;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserProfileSummary {
        private UUID id;
        private String firstName;
        private String lastName;
        private String keycloakId;
        // Add other essential fields but NO emailDetails collection
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BusinessProfileSummary {
        private UUID id;
        private String businessName;
        private String keycloakId;
        // Add other essential fields but NO emailDetails collection
    }
}

