package com.api.efa.dto.company;

import com.api.efa.domain.*;
import com.api.efa.util.CompanyRole;
import com.api.efa.util.ContactType;
import com.api.efa.util.Industry;
import com.api.efa.util.VerificationStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Collections;

@Data
public class CompanyRequest {
    @NotBlank(message = "Legal name is required")
    private String legalName;
    
    @NotBlank(message = "Registration number is required")
    private String registrationNumber;
    
    @NotNull(message = "Industry is required")
    private Industry industry;
    
    @NotBlank(message = "Contact email is required")
    @Email(message = "Invalid email format")
    private String contactEmail;
    
    private String webhookUrl;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    private String zipCode;
    private String phoneNumber;

    public Company toEntity() {
        Company company = new Company();
        company.setLegalName(legalName);
        company.setRegistrationNumber(registrationNumber);
        company.setIndustry(industry);

        company.setWebhookUrl(webhookUrl);

        // Optional fields
        EmailDetail emailDetail = new EmailDetail();
        emailDetail.setEmail(email);
        emailDetail.setDefaultEmail(true);
        emailDetail.setEmailDetailVerificationStatus(VerificationStatus.PENDING);
        emailDetail.setEmailContactType(ContactType.PRIMARY);

        PhoneNumber phone = new PhoneNumber();
        phone.setZipCode(zipCode);
        phone.setPhoneNumber(phoneNumber);
        phone.setDefaultPhoneNumber(true);
        phone.setPhoneContactType(ContactType.PRIMARY);
        phone.setPhoneNumberVerificationStatus(VerificationStatus.PENDING);

//        CompanyUser companyUser = new CompanyUser();
//        companyUser.setRole(CompanyRole.COMPANY_ADMIN);
//        company.set(Collections.singleton(companyAdmin));

        return company;
    }
}
