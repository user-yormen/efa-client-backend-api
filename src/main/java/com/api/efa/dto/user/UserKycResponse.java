package com.api.efa.dto.user;

import com.api.efa.domain.User;
import com.api.efa.dto.BaseResponse;
import com.api.efa.util.KycStatus;
import com.api.efa.util.RiskProfile;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Response DTO for user KYC information.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
public class UserKycResponse extends BaseResponse<UserKycResponse> {
    
    private UUID id;
    private UUID userId;
    private String fullName;
    private String email;
    private String phoneNumber;
    private RiskProfile riskProfile;
    private KycStatus kycStatus;
    private String address;
    private LocalDate dateOfBirth;
    private String nationalId;
    private Instant kycVerifiedAt;
    private Instant kycSubmittedAt;
    
    /**
     * Creates a UserKycResponse from a User entity.
     *
     * @param user the User entity to convert
     * @return a new UserKycResponse instance
     */
    public static UserKycResponse fromEntity(User user) {
        UserKycResponse response = UserKycResponse.builder()
//                .userId(user.getUserId())
                .fullName(user.getFullName())
//                .email(user.getUsername())
                .phoneNumber(user.getPhoneNumber())
//                .riskProfile(user.getRiskProfile())
//                .kycStatus(user.getKycStatus())
//                .address(user.getAddress())
//                .dateOfBirth(user.getDateOfBirth())
//                .nationalId(user.getNationalId())
//                .kycVerifiedAt(user.getKycVerifiedAt())
//                .kycSubmittedAt(user.getKycSubmittedAt())
                .build();
        
        response.setSuccess(true);
        response.setTimestamp(Instant.now());
        return response;
    }
}
