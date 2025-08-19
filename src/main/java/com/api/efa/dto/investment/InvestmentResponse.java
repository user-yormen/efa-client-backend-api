package com.api.efa.dto.investment;

import com.api.efa.domain.InvestmentRequest;
import com.api.efa.dto.BaseResponse;
import com.api.efa.util.InstrumentType;
import com.api.efa.util.InvestmentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/**
 * Response DTO for investment requests.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
public class InvestmentResponse extends BaseResponse<InvestmentResponse> {
    private UUID id;
    private UUID userId;
    private String userName;
    private String userEmail;
    private String instrumentName;
    private Set<InstrumentType> instrumentType;
    private BigDecimal amount;
    private InvestmentStatus status;
    private String rejectionReason;
    private Instant submittedAt;
    private Instant processedAt;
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
     * Creates an InvestmentResponse from an InvestmentRequest entity.
     *
     * @param request the InvestmentRequest entity to convert
     * @return a new InvestmentResponse instance
     */
    public static InvestmentResponse fromEntity(InvestmentRequest request) {
        InvestmentResponse response = InvestmentResponse.builder()
                .id(request.getId())
//                .userId(request.getUser().getUserId())
//                .userName(request.getUser().getFullName())
//                .userEmail(request.getUser().getUsername())
                .instrumentName(request.getInstrument().getAppName())
                .instrumentType(request.getInstrument().getTypes())
                .amount(request.getAmount())
                .status(InvestmentStatus.valueOf(request.getStatus().name()))
                .rejectionReason(request.getRejectionReason())
                .submittedAt(request.getSubmittedAt())
                .processedAt(request.getProcessedAt())
                .company(CompanyInfo.builder()
                        .id(request.getCompany().getId())
                        .legalName(request.getCompany().getLegalName())
                        .build())
                .createdAt(request.getCreatedAt())
                .updatedAt(request.getUpdatedAt())
                .build();
        
        response.setSuccess(true);
        response.setTimestamp(Instant.now());
        return response;
    }
}