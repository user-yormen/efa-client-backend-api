package com.api.efa.dto.instrument;

import com.api.efa.util.AuthenticationType;
import com.api.efa.util.InstrumentType;
import com.api.efa.util.RiskCategory;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

@Data
public class InstrumentRequest {
//    @NotNull(message = "Instrument ID is required")
    private UUID id;

    @NotBlank(message = "Instrument name is required")
    private String appName;

    @NotBlank(message = "Instrument name is required")
    private String logoUrl;

    private String companyWebsiteUrl;

    private String companyLogoUrl;

    @NotNull(message = "Instrument type is required")
    private Set<InstrumentType> types;
    
    @Min(value = 1, message = "Risk level must be at least 1")
    @Max(value = 5, message = "Risk level cannot exceed 5")
    private int riskLevel;

    @NotNull(message = "Risk category is required")
    private RiskCategory riskCategory;

    @DecimalMin(value = "0.00", inclusive = false, message = "Minimum investment must be greater than 0")
    @NotNull(message = "Minimum investment amount is required")
    private BigDecimal minInvestmentAmount;
    
    @DecimalMin(value = "0.00", message = "Expected return rate cannot be negative")
    private BigDecimal expectedReturnRate;
    
    private InstrumentDetailDto details;

    private boolean active;

    private UUID companyId;

    private WebhookConfigInfo webhookConfig;

    @Data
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
    public static class WebhookConfigInfo {
        private String appId;
        private String webhookUrl;
        private String webhookMethod;
        private String webhookDescription;
        private String webhookSecretKey;
        private AuthenticationType authType;
        private boolean webhookAuthRequired;
        private boolean secured;
        private boolean active;
        private String appWebhookSecret;
    }
}
