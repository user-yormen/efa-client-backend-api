package com.api.efa.dto.company;

import com.api.efa.domain.Company;
import com.api.efa.dto.BaseResponse;
import com.api.efa.util.Industry;
import com.api.efa.util.VerificationStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for company information.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
public class CompanyResponse extends BaseResponse<CompanyResponse> {
    private UUID id;
    private String legalName;
    private String registrationNumber;
    private Industry industry;
    private VerificationStatus verificationStatus;
    private String contactEmail;
    private String webhookUrl;
    private Instant createdAt;
    private Instant updatedAt;

    /**
     * Creates a CompanyResponse from a Company entity.
     *
     * @param company the Company entity to convert
     * @return a new CompanyResponse instance
     */
    public static CompanyResponse fromEntity(Company company) {
        CompanyResponse response = CompanyResponse.builder()
                .id(company.getId())
                .legalName(company.getLegalName())
                .registrationNumber(company.getRegistrationNumber())
                .industry(company.getIndustry())
                .verificationStatus(company.getVerificationStatus())
//                .contactEmail(company.getContactEmail())
                .webhookUrl(company.getWebhookUrl())
                .createdAt(company.getCreatedAt())
                .updatedAt(company.getUpdatedAt())
                .build();
        
        response.setSuccess(true);
        response.setTimestamp(Instant.now());
        return response;
    }
}
