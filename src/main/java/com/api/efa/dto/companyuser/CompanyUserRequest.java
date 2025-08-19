package com.api.efa.dto.companyuser;


import com.api.efa.dto.contact.EmailDetailRequest;
import com.api.efa.dto.contact.PhoneNumberRequest;
import com.api.efa.dto.user.UserKycRequest;
import com.api.efa.util.CompanyRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class CompanyUserRequest {
    private String id;
    private UUID company;
    private CompanyRole role;

    //User user;
    private UUID user;

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank(message = "Email is required")
    private EmailDetailRequest email;

    @NotBlank(message = "Phone number is required")
    private PhoneNumberRequest phoneNumber;

}
