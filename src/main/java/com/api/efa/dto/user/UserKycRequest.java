package com.api.efa.dto.user;

import com.api.efa.domain.User;
import com.api.efa.util.RiskProfile;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserKycRequest {
    
    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;
    
    @NotBlank(message = "Phone number is required")
    private String phoneNumber;
    
    @NotNull(message = "Risk profile is required")
    private RiskProfile riskProfile;
    
    // Additional KYC fields can be added here as needed
    private String address;
    private String dateOfBirth;
    private String nationalId;
    
    // Document verification fields
    private String idDocumentUrl;
    private String proofOfAddressUrl;
}
