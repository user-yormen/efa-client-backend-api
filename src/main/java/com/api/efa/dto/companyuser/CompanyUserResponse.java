package com.api.efa.dto.companyuser;

import com.api.efa.domain.CompanyUser;
import com.api.efa.dto.contact.EmailDetailRequest;
import com.api.efa.dto.contact.PhoneNumberRequest;
import com.api.efa.util.CompanyRole;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
public class CompanyUserResponse{
    String id;
    private UUID company;
    private CompanyRole roles;

    //User user;
    private UUID user;

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank(message = "Email is required")
    private Set<EmailDetailRequest> email;

    @NotBlank(message = "Phone number is required")
    private PhoneNumberRequest phoneNumber;

    public static CompanyUserResponse fromEntityToResponseDto(CompanyUser companyUser) {
        return CompanyUserResponse.builder()
                .id(companyUser.getId())
                .build();
    }
}
