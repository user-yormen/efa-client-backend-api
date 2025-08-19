package com.api.efa.dto.company;

import com.api.efa.domain.CompanyAdmin;
import com.api.efa.dto.BaseResponse;
import com.api.efa.util.CompanyRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for company admin information.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
public class CompanyAdminResponse extends BaseResponse<CompanyAdminResponse> {
    
    private UUID id;
    private String userId;
    private CompanyRole role;
    private CompanyInfo company;
    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @lombok.Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompanyInfo {
        private UUID id;
        private String legalName;
    }
    
    /**
     * Creates a CompanyAdminResponse from a CompanyAdmin entity.
     *
     * @param admin the CompanyAdmin entity to convert
     * @return a new CompanyAdminResponse instance
     */
    public static CompanyAdminResponse fromEntity(CompanyAdmin admin) {
        CompanyAdminResponse response = CompanyAdminResponse.builder()
                .id(admin.getId())
                .userId(admin.getUserId())
                .role(admin.getRole())
//                .company(CompanyInfo.builder()
//                        .id(admin.getCompany().getId())
//                        .legalName(admin.getCompany().getLegalName())
//                        .build())
                .createdAt(admin.getCreatedAt())
                .updatedAt(admin.getUpdatedAt())
                .build();
        
        response.setSuccess(true);
        response.setTimestamp(Instant.now());
        return response;
    }
}
