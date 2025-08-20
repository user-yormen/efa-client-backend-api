package com.api.efa.dto.instrument;

import com.api.efa.domain.ApplicationInvestment;
import com.api.efa.domain.Company;
import com.api.efa.domain.WebhookConfig;
import com.api.efa.dto.BaseResponse;
import com.api.efa.dto.webhook.WebhookConfigDto;
import com.api.efa.util.*;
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
 * Response DTO for investment instruments.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
public class InstrumentResponse extends BaseResponse<InstrumentResponse> {
    private UUID id;
    private String appName;
    private String logoUrl;
    private Set<InstrumentType> types;
    private int riskLevel;
    private RiskCategory riskCategory;
    private BigDecimal minInvestmentAmount;
    private BigDecimal expectedReturnRate;
    private boolean active;
    private CompanyInfo company;
    private InstrumentDetailDto details;
    private WebhookConfigInfo appWebhookConfig;
    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @lombok.Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompanyInfo {
        private UUID id;
        private String legalName;
        private VerificationStatus verificationStatus;
        private String companyWebsiteUrl;
        private String companyLogoUrl;
    }

    @Data
    @lombok.Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InstrumentDetailDto {
        private String description;
        private String termsAndConditionsUrl;
        private String regulatoryApprovalId;
        private String riskDisclosure;
        private String prospectusUrl;
        private Boolean secured;
        private String earlyWithdrawalPenalty;
        private Integer maturityPeriodDays;
    }

    @Data
    @lombok.Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WebhookConfigInfo {
        private UUID id;
//        private String name;
//        private String url;
//        private String secret;

        private String appId;
        private String webhookUrl;
        private RequestType webhookMethod;
        private String webhookDescription;
        private String webhookSecretKey;
        private AuthenticationType authType;
        private boolean webhookAuthRequired;
        private boolean secured;
        private boolean active;
        private String appWebhookSecret;
    }

    /**
     * Creates an InstrumentResponse from an ApplicationInvestment entity.
     *
     * @param instrument the ApplicationInvestment entity to convert
     * @return a new InstrumentResponse instance
     */
    public static InstrumentResponse fromEntity(ApplicationInvestment instrument) {
        InstrumentResponse response = InstrumentResponse.builder()
                .id(instrument.getId())
                .appName(instrument.getAppName())
                .logoUrl(instrument.getLogoUrl())
                .types(instrument.getTypes())
                .riskLevel(instrument.getRiskLevel())
                .riskCategory(instrument.getRiskCategory())
                .minInvestmentAmount(instrument.getMinInvestmentAmount())
                .expectedReturnRate(instrument.getExpectedReturnRate())
                .minInvestmentAmount(instrument.getMinInvestmentAmount())
                .active(instrument.isActive())
                .company(CompanyInfo.builder()
                        .id(instrument.getCompany().getId())
                        .legalName(instrument.getCompany().getLegalName())
                        .companyWebsiteUrl(instrument.getCompany().getCompanyWebsiteUrl())
                        .companyLogoUrl(instrument.getCompany().getCompanyLogoUrl())
                        .verificationStatus(instrument.getCompany().getVerificationStatus())
                        .build())
                .createdAt(instrument.getCreatedAt())
                .updatedAt(instrument.getUpdatedAt())
                .build();

        if (instrument.getDetails() != null) {
            response.setDetails(InstrumentDetailDto.builder()
                    .description(instrument.getDetails().getDescription())
                    .termsAndConditionsUrl(instrument.getDetails().getTermsAndConditionsUrl())
                    .regulatoryApprovalId(instrument.getDetails().getRegulatoryApprovalId())
                    .riskDisclosure(instrument.getDetails().getRiskDisclosure())
                    .prospectusUrl(instrument.getDetails().getProspectusUrl())
                    .secured(instrument.getDetails().isSecured())
                    .earlyWithdrawalPenalty(instrument.getDetails().getEarlyWithdrawalPenalty())
                    .maturityPeriodDays(instrument.getDetails().getMaturityPeriodDays())
                    .build());
        }

        if (instrument.getAppWebhookConfig() != null) {
            WebhookConfig webhookConfigDto = instrument.getAppWebhookConfig();
            response.setAppWebhookConfig(WebhookConfigInfo.builder()
                    .id(instrument.getAppWebhookConfig().getId())
                    .appId(instrument.getAppWebhookConfig().getAppId())
                    .webhookUrl(instrument.getAppWebhookConfig().getUrl())
                    .webhookMethod(instrument.getAppWebhookConfig().getRequestType())
                    .webhookDescription(instrument.getAppWebhookConfig().getDescription())
                    .webhookSecretKey(instrument.getAppWebhookConfig().getSecretKey())
                    .authType(instrument.getAppWebhookConfig().getAuthenticationType())
                    .webhookAuthRequired(instrument.getAppWebhookConfig().isAuthenticationRequired())
//                    .secured(instrument.getAppWebhookConfig().isSecured())
                    .active(instrument.getAppWebhookConfig().isActive())
                    .build()
            );
        }
        
        response.setSuccess(true);
        response.setTimestamp(Instant.now());
        return response;
    }
    public static InstrumentResponse fromEntity(ApplicationInvestment instrument, Company company) {
        InstrumentResponse response = InstrumentResponse.builder()
                .id(instrument.getId())
                .appName(instrument.getAppName())
                .types(instrument.getTypes())
                .riskLevel(instrument.getRiskLevel())
                .riskCategory(instrument.getRiskCategory())
                .minInvestmentAmount(instrument.getMinInvestmentAmount())
                .expectedReturnRate(instrument.getExpectedReturnRate())
                .active(instrument.isActive())
                .company(CompanyInfo.builder()
                        .id(company.getId())
                        .legalName(company.getLegalName())
                        .verificationStatus(company.getVerificationStatus())
                        .build())
                .details(InstrumentDetailDto.builder()
                        .description(instrument.getDetails().getDescription())
                        .termsAndConditionsUrl(instrument.getDetails().getTermsAndConditionsUrl())
                        .regulatoryApprovalId(instrument.getDetails().getRegulatoryApprovalId())
                        .riskDisclosure(instrument.getDetails().getRiskDisclosure())
                        .prospectusUrl(instrument.getDetails().getProspectusUrl())
                        .secured(instrument.getDetails().isSecured())
                        .earlyWithdrawalPenalty(instrument.getDetails().getEarlyWithdrawalPenalty())
                        .maturityPeriodDays(instrument.getDetails().getMaturityPeriodDays())
                        .build())
                .createdAt(instrument.getCreatedAt())
                .updatedAt(instrument.getUpdatedAt())
                .build();

        response.setSuccess(true);
        response.setTimestamp(Instant.now());
        return response;
    }

    public static InstrumentResponse fromEntity(ApplicationInvestment instrument, Company company, WebhookConfig appWebhookConfig) {
        InstrumentResponse response = InstrumentResponse.builder()
                .id(instrument.getId())
                .appName(instrument.getAppName())
                .logoUrl(instrument.getLogoUrl())
                .types(instrument.getTypes())
                .riskLevel(instrument.getRiskLevel())
                .riskCategory(instrument.getRiskCategory())
                .minInvestmentAmount(instrument.getMinInvestmentAmount())
                .expectedReturnRate(instrument.getExpectedReturnRate())
                .active(instrument.isActive())
                .company(CompanyInfo.builder()
                        .id(company.getId())
                        .legalName(company.getLegalName())
                        .verificationStatus(company.getVerificationStatus())
                        .build())
                .createdAt(instrument.getCreatedAt())
                .updatedAt(instrument.getUpdatedAt())
                .build();

        if (instrument.getDetails() != null) {
            response.setDetails(InstrumentDetailDto.builder()
                    .description(instrument.getDetails().getDescription())
                    .termsAndConditionsUrl(instrument.getDetails().getTermsAndConditionsUrl())
                    .regulatoryApprovalId(instrument.getDetails().getRegulatoryApprovalId())
                    .riskDisclosure(instrument.getDetails().getRiskDisclosure())
                    .prospectusUrl(instrument.getDetails().getProspectusUrl())
                    .secured(instrument.getDetails().isSecured())
                    .earlyWithdrawalPenalty(instrument.getDetails().getEarlyWithdrawalPenalty())
                    .maturityPeriodDays(instrument.getDetails().getMaturityPeriodDays())
                    .build());
        }

        if (appWebhookConfig != null) {
//            response.setWebhookConfig(WebhookConfigInfo.builder()
//                    .id(appWebhookConfig.getId())
//                    .webhookDescription(appWebhookConfig.getDescription())
//                    .webhookUrl(appWebhookConfig.getUrl())
//                    .authType(appWebhookConfig.getAuthenticationType())
//                    .build());

            response.setAppWebhookConfig(WebhookConfigInfo.builder()
                    .id(instrument.getAppWebhookConfig().getId())
                    .appId(instrument.getAppWebhookConfig().getAppId())
                    .webhookUrl(instrument.getAppWebhookConfig().getUrl())
                    .webhookMethod(instrument.getAppWebhookConfig().getRequestType())
                    .webhookDescription(instrument.getAppWebhookConfig().getDescription())
                    .webhookSecretKey(instrument.getAppWebhookConfig().getSecretKey())
                    .authType(instrument.getAppWebhookConfig().getAuthenticationType())
                    .webhookAuthRequired(instrument.getAppWebhookConfig().isAuthenticationRequired())
//                    .secured(instrument.getAppWebhookConfig().isSecured())
                    .active(instrument.getAppWebhookConfig().isActive())
                    .build()
            );
        }

        response.setSuccess(true);
        response.setTimestamp(Instant.now());
        return response;
    }
}
